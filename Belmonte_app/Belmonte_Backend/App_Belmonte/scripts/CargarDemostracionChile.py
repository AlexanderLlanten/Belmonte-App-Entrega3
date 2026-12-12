"""Carga de demostración por API; verificación de persistencia en PostgreSQL local."""
import argparse
import csv
import datetime as dt
import hashlib
import json
import os
from pathlib import Path
import secrets
import sys
import time
import urllib.error
import urllib.request

BACKEND = Path(__file__).resolve().parent.parent
PROJECT = BACKEND.parent.parent
DATA = BACKEND / 'datos-demo'
PRIVATE = DATA / 'PRIVADO'
CONFIG = Path(__file__).with_name('demo-chile.json')
MANIFEST = DATA / 'manifest.json'
SECRET_FILE = PRIVATE / 'cuentas.json'
API = 'http://127.0.0.1:8080'
HTTP = urllib.request.build_opener(urllib.request.ProxyHandler({}))
STATES = ['PENDIENTE', 'ASIGNADO', 'EN_CURSO', 'FINALIZADO']
WRITES = 0


class SeedError(Exception):
    pass


def save_json(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    temporary = path.with_name(path.name + '.' + secrets.token_hex(4) + '.tmp')
    payload = json.dumps(value, ensure_ascii=False, indent=2)
    for attempt in range(8):
        try:
            temporary.write_text(payload, encoding='utf-8')
            temporary.replace(path)
            return
        except PermissionError:
            if attempt == 7:
                raise SeedError('El archivo local '+path.name+' esta en uso; cierra el programa que lo tenga abierto y repite la comprobacion') from None
            time.sleep(0.3)


def env_file():
    result = {}
    for line in (BACKEND / '.env').read_text(encoding='utf-8-sig').splitlines():
        if '=' in line and not line.lstrip().startswith('#'):
            key, value = line.split('=', 1)
            result[key.strip()] = value.strip().strip('"').strip("'")
    return result


def request(method, path, *, token=None, body=None):
    global WRITES
    headers = {'Accept': 'application/json'}
    data = None
    if token:
        headers['Authorization'] = 'Bearer ' + token
    if body is not None:
        headers['Content-Type'] = 'application/json; charset=utf-8'
        data = json.dumps(body, ensure_ascii=False).encode('utf-8')
    try:
        with HTTP.open(urllib.request.Request(API + path, data=data, headers=headers, method=method), timeout=30) as response:
            result = json.load(response)
        if method in ('POST', 'PUT', 'PATCH', 'DELETE') and path != '/api/auth/login':
            WRITES += 1
        return result
    except urllib.error.HTTPError as error:
        # No imprimir cuerpos con contraseñas, tokens o códigos QR.
        raise SeedError(f'API {method} {path}: HTTP {error.code}') from None
    except urllib.error.URLError:
        raise SeedError('El backend no esta disponible en localhost:8080') from None


def login(email, password):
    result = request('POST', '/api/auth/login', body={'correo': email, 'password': password})
    return result['token'], result['usuario']


def database_connections(values):
    pg_bin = Path(r'C:\Program Files\PostgreSQL\18\bin')
    global DLL_DIRECTORY
    DLL_DIRECTORY = os.add_dll_directory(str(pg_bin))
    os.environ['PATH'] = str(pg_bin) + ';' + os.environ.get('PATH', '')
    import psycopg
    connections = {}
    for service in ('usuarios', 'traslados', 'qr'):
        key = 'PG_' + service.upper()
        connections[service] = psycopg.connect(host='127.0.0.1', port=int(values.get('PG_PORT', '5432')),
            dbname='bd_' + service, user=values.get(key + '_USER', 'belmonte_' + service),
            password=values[key + '_PASS'], autocommit=True,
            options='-c timezone=UTC -c default_transaction_read_only=on', connect_timeout=10)
    return connections


def canonical(row):
    return json.dumps(row, ensure_ascii=False, default=str, sort_keys=True, separators=(',', ':'))


def before_snapshot(connections, folder):
    from psycopg import sql
    snapshot = {}
    for service, connection in connections.items():
        snapshot[service] = {}
        tables = connection.execute("SELECT tablename FROM pg_tables WHERE schemaname='public' ORDER BY tablename").fetchall()
        for (table,) in tables:
            cursor = connection.execute(sql.SQL('SELECT * FROM public.{} ORDER BY 1').format(sql.Identifier(table)))
            names = [column.name for column in cursor.description]
            snapshot[service][table] = [dict(zip(names, row)) for row in cursor.fetchall()]
    # Respaldo de filas fuera del proyecto y de la entrega de código.
    save_json(folder / 'filas-antes.json', json.loads(canonical(snapshot)))
    return snapshot


def verify_previous(connections, before):
    from psycopg import sql
    for service, tables in before.items():
        for table, rows in tables.items():
            if not rows:
                continue
            key = 'installed_rank' if table == 'flyway_schema_history' else 'id'
            ids = [row[key] for row in rows]
            cursor = connections[service].execute(sql.SQL('SELECT * FROM public.{} WHERE {}=ANY(%s) ORDER BY 1')
                .format(sql.Identifier(table), sql.Identifier(key)), (ids,))
            names = [column.name for column in cursor.description]
            actual = [dict(zip(names, row)) for row in cursor.fetchall()]
            if canonical(actual) != canonical(rows):
                raise SeedError('Cambió un registro previo en ' + table)


def create_plan(config, base_date):
    plans = []
    assigned_days = {0: 0, 1: 0, 2: 2, 3: 4, 4: 0, 5: 1, 8: 0, 9: 1}
    assigned_hours = {0:'09:30',1:'15:30',2:'10:00',3:'13:30',4:'11:30',5:'13:00',8:'12:30',9:'10:00'}
    airport_keys = {'scl','la_florida','anf','carriel','araucania','tepual','iqq','puq'}
    for group in config['grupos']:
        index = group['solicitante']
        for leg, route in enumerate(group['rutas']):
            if leg == 0:
                state, offset = 'PENDIENTE', index % 7
                hour = f'{10 + index//4:02d}:{(index%4)*15:02d}'
            elif leg == 1 and index < 8:
                state, offset, hour = 'FINALIZADO', -(index+1), '11:00'
            elif (leg == 1 and index >= 8) or (leg == 2 and index in (6,7)):
                state, offset = 'EN_CURSO', 0
                hour = {6:'00:05',7:'00:10',8:'00:15',9:'00:20'}[index]
            else:
                state, offset, hour = 'ASIGNADO', assigned_days[index], assigned_hours[index]
            origin, destination = (config['lugares'][key] for key in route)
            number = len(plans) + 1
            plans.append({
                'clave': f'CL-{number:03d}', 'solicitante': index, 'conductor': group['conductor'],
                'estado_objetivo': state, 'qr_objetivo': state == 'FINALIZADO' or (state == 'EN_CURSO' and index in (6,8)),
                'reasignar': index == 1 and state == 'ASIGNADO',
                'body': {
                    'pasajero': config['solicitantes'][index]['nombre'],
                    'fecha': (base_date + dt.timedelta(days=offset)).isoformat(), 'hora': hour,
                    'origen': origin['nombre'], 'destino': destination['nombre'],
                    'numeroVuelo': f'SIM-CL{100+number}' if set(route) & airport_keys else None,
                    'latitudOrigen': origin['lat'], 'longitudOrigen': origin['lon'],
                    'latitudDestino': destination['lat'], 'longitudDestino': destination['lon']
                }
            })
    if len(plans) != 30:
        raise SeedError('El plan no contiene treinta viajes')
    for plan in plans:
        for prefix in ('Origen', 'Destino'):
            if not (-54 < plan['body']['latitud'+prefix] < -18 and -74 < plan['body']['longitud'+prefix] < -69):
                raise SeedError('Hay una coordenada fuera del conjunto geografico de Chile previsto')
    return plans


def trip_key(trip):
    return (trip['solicitanteId'], trip['pasajero'], trip['fecha'], trip['hora'][:5], trip['origen'], trip['destino'])


def write_csv(path, rows, fields):
    with path.open('w', encoding='utf-8-sig', newline='') as output:
        writer = csv.DictWriter(output, fieldnames=fields, extrasaction='ignore')
        writer.writeheader()
        writer.writerows(rows)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--fecha-base', default=None)
    parser.add_argument('--verificar', action='store_true')
    args = parser.parse_args()
    config = json.loads(CONFIG.read_text(encoding='utf-8-sig'))
    values = env_file()
    admin_password = values.get('BELMONTE_SEED_PASSWORD', '')
    if not admin_password:
        raise SeedError('Se necesita la credencial local de la cuenta administradora demo')
    admin_token, admin = login('administrador@belmonte.local', admin_password)
    if admin['rol'] != 'ADMINISTRADOR':
        raise SeedError('La cuenta no tiene rol administrador')
    users_before = request('GET', '/api/usuarios', token=admin_token)
    if sum(user['rol'] == 'ADMINISTRADOR' for user in users_before) != 1:
        raise SeedError('La instancia no contiene el unico administrador esperado; se conserva sin cambios')
    connections = database_connections(values)
    try:
        DATA.mkdir(exist_ok=True)
        PRIVATE.mkdir(exist_ok=True)
        if MANIFEST.exists():
            manifest = json.loads(MANIFEST.read_text(encoding='utf-8'))
        else:
            if args.verificar:
                raise SeedError('Todavia no existe una carga para verificar')
            base_date = dt.date.fromisoformat(args.fecha_base) if args.fecha_base else dt.datetime.now().astimezone().date()
            external = Path(os.environ.get('BELMONTE_RESPALDOS_DIR',
                str(Path.home() / 'Documents' / 'Codex' / 'Resguardo_Privado_Belmonte' / 'datos-demo'))).expanduser().resolve()
            if external == PROJECT.resolve() or PROJECT.resolve() in external.parents:
                raise SeedError('La carpeta de resguardo debe estar fuera del proyecto final')
            backup = external / ('datos-demo-chile-' + secrets.token_hex(5))
            snapshot = before_snapshot(connections, backup)
            manifest = {'dataset': config['dataset'], 'fecha_base': base_date.isoformat(), 'status':'in_progress',
                        'backup':str(backup), 'cuentas_previas':[u['id'] for u in users_before],
                        'plan':create_plan(config, base_date), 'viajes':{}}
            save_json(MANIFEST, manifest)
        if manifest['dataset'] != config['dataset']:
            raise SeedError('La carpeta contiene otro conjunto de datos')
        original_manifest = canonical(manifest)
        completed = manifest.get('status') == 'complete'
        if SECRET_FILE.exists():
            credentials = json.loads(SECRET_FILE.read_text(encoding='utf-8'))
        else:
            if args.verificar or completed:
                raise SeedError('Falta el archivo privado de acceso; no se restablecen contrasenas')
            existing = {u['correo'] for u in users_before}
            records = config['solicitantes'] + config['conductores']
            if existing.intersection(record['correo'] for record in records):
                raise SeedError('Hay correos demo existentes sin credenciales guardadas; no se modifican')
            credentials = {r['correo']:admin_password for r in records}
            save_json(SECRET_FILE, credentials)
        user_map = {u['correo']:u for u in request('GET', '/api/usuarios', token=admin_token)}
        tokens, people = {admin['id']:admin_token}, []
        for email in ('solicitante@belmonte.local', 'conductor@belmonte.local'):
            if email in user_map:
                token, confirmed = login(email, credentials.get(email, admin_password))
                if confirmed['id'] != user_map[email]['id'] or confirmed['rol'] != user_map[email]['rol']:
                    raise SeedError('No coincide una de las cuentas iniciales de demostracion')
                tokens[confirmed['id']] = token
        for role, records in (('SOLICITANTE',config['solicitantes']),('CONDUCTOR',config['conductores'])):
            for record in records:
                email = record['correo']
                if email not in user_map:
                    if args.verificar or completed:
                        raise SeedError('Falta una cuenta de la demostracion; no se recrea en modo verificacion')
                    user_map[email] = request('POST','/api/usuarios',token=admin_token,
                        body={**record,'password':credentials[email],'rol':role})
                user = user_map[email]
                if user['rol'] != role or user['nombre'] != record['nombre']:
                    raise SeedError('Una cuenta existente no coincide con el perfil previsto')
                token, confirmed = login(email, credentials[email])
                if confirmed['id'] != user['id']:
                    raise SeedError('La autenticacion no coincide con el usuario creado')
                tokens[user['id']] = token
                people.append(user)
        print('Cuentas verificadas: 10 solicitantes, 6 conductores y el administrador existente.',flush=True)

        all_trips = request('GET','/api/traslados',token=admin_token)
        by_key = {trip_key(t):t for t in all_trips}
        for plan in manifest['plan']:
            owner = user_map[config['solicitantes'][plan['solicitante']]['correo']]
            driver = user_map[config['conductores'][plan['conductor']]['correo']]
            expected = {**plan['body'],'solicitanteId':owner['id']}
            key = trip_key(expected)
            trip = by_key.get(key)
            if trip is None:
                if args.verificar or completed:
                    raise SeedError('No se encontro un viaje de la carga registrada')
                trip = request('POST','/api/traslados',token=tokens[owner['id']],body=plan['body'])
                by_key[key] = trip
            trip_id = trip['id']
            manifest['viajes'][plan['clave']] = trip_id
            if not (args.verificar or completed):
                save_json(MANIFEST,manifest)
            if not (args.verificar or completed):
                desired = plan['estado_objetivo']
                if desired != 'PENDIENTE' and trip['estado'] == 'PENDIENTE':
                    if plan['reasignar']:
                        initial = user_map[config['conductores'][2]['correo']]
                        trip = request('PUT',f'/api/traslados/{trip_id}/asignacion',token=admin_token,body={'conductorId':initial['id']})
                    trip = request('PUT',f'/api/traslados/{trip_id}/asignacion',token=admin_token,body={'conductorId':driver['id']})
                elif desired != 'PENDIENTE' and trip['estado'] == 'ASIGNADO' and trip['conductorId'] != driver['id']:
                    trip = request('PUT',f'/api/traslados/{trip_id}/asignacion',token=admin_token,body={'conductorId':driver['id']})
                if desired in ('EN_CURSO','FINALIZADO') and trip['estado'] == 'ASIGNADO':
                    trip = request('POST',f'/api/traslados/{trip_id}/iniciar',token=tokens[driver['id']],body={})
                if plan['qr_objetivo'] and trip['estado'] == 'EN_CURSO':
                    status = request('GET',f'/api/qr/validaciones/viaje/{trip_id}',token=admin_token)
                    if not status['validado']:
                        code = request('GET',f'/api/traslados/{trip_id}/codigo-qr',token=tokens[owner['id']])['codigo']
                        request('POST','/api/qr/validaciones',token=tokens[driver['id']],body={'solicitudId':trip_id,'codigo':code})
                if desired == 'FINALIZADO' and trip['estado'] == 'EN_CURSO':
                    trip = request('POST',f'/api/traslados/{trip_id}/finalizar',token=tokens[driver['id']],body={})
            print(f"{plan['clave']}: viaje {trip_id}, {trip['estado']}",flush=True)

        # Comprobar los objetos completos, pertenencia por cuenta y persistencia real.
        trip_rows, qr_rows, state_counts = [], [], {state:0 for state in STATES}
        user_ids = [person['id'] for person in people]
        native_users = connections['usuarios'].execute('SELECT id,nombre,correo,rol,password_hash FROM usuario WHERE id=ANY(%s)',(user_ids,)).fetchall()
        if len(native_users) != 16 or any(not row[4].startswith(('$2a$','$2b$','$2y$')) for row in native_users):
            raise SeedError('Las cuentas no estan persistidas con BCrypt')
        native_ids = set(row[0] for row in native_users)
        detail_by_id = {}
        expected_sequence = {1:[(None,'PENDIENTE')],2:[(None,'PENDIENTE'),('PENDIENTE','ASIGNADO')],
            3:[(None,'PENDIENTE'),('PENDIENTE','ASIGNADO'),('ASIGNADO','EN_CURSO')],
            4:[(None,'PENDIENTE'),('PENDIENTE','ASIGNADO'),('ASIGNADO','EN_CURSO'),('EN_CURSO','FINALIZADO')]}
        for plan in manifest['plan']:
            trip_id = manifest['viajes'][plan['clave']]
            detail = request('GET',f'/api/traslados/{trip_id}',token=admin_token)
            detail_by_id[trip_id] = detail
            if STATES.index(detail['estado']) < STATES.index(plan['estado_objetivo']):
                raise SeedError('Un traslado no alcanzo su estado previsto')
            if detail['solicitanteId'] not in native_ids:
                raise SeedError('No se encontro el solicitante del viaje en bd_usuarios')
            for field in ('pasajero','fecha','origen','destino','numeroVuelo','latitudOrigen','longitudOrigen','latitudDestino','longitudDestino'):
                if detail.get(field) != plan['body'].get(field):
                    raise SeedError('No coincide el detalle de un traslado')
            history = request('GET',f'/api/traslados/{trip_id}/historial',token=admin_token)
            assignments = request('GET',f'/api/traslados/{trip_id}/asignaciones',token=admin_token)
            validation = request('GET',f'/api/qr/validaciones/viaje/{trip_id}',token=admin_token)
            expected = STATES.index(detail['estado'])+1
            native_history = connections['traslados'].execute('SELECT estado_anterior,estado_nuevo FROM historial_estado WHERE solicitud_id=%s ORDER BY id',(trip_id,)).fetchall()
            if native_history != expected_sequence[expected] or len(history) != expected:
                raise SeedError('El historial de un viaje no es consistente')
            stored = connections['traslados'].execute('SELECT solicitante_id,conductor_id,estado,fecha,hora,latitud_origen,longitud_origen,latitud_destino,longitud_destino,codigo_qr FROM solicitud_traslado WHERE id=%s',(trip_id,)).fetchone()
            if not stored or (stored[0],stored[1],stored[2],str(stored[3]),str(stored[4])[:5]) != (detail['solicitanteId'],detail['conductorId'],detail['estado'],detail['fecha'],plan['body']['hora']):
                raise SeedError('El viaje no coincide con bd_traslados')
            if tuple(stored[5:9]) != tuple(plan['body'][key] for key in ('latitudOrigen','longitudOrigen','latitudDestino','longitudDestino')):
                raise SeedError('Las coordenadas no coinciden con PostgreSQL')
            native_assignments=connections['traslados'].execute('SELECT conductor_id,administrador_id,fecha_fin FROM asignacion_viaje WHERE solicitud_id=%s ORDER BY id',(trip_id,)).fetchall()
            if len(native_assignments)!=len(assignments) or any(row[1]!=admin['id'] for row in native_assignments):
                raise SeedError('Las asignaciones no coinciden con PostgreSQL')
            if native_assignments and (native_assignments[-1][0]!=detail['conductorId'] or native_assignments[-1][2] is not None or any(row[2] is None for row in native_assignments[:-1])):
                raise SeedError('La asignacion vigente no coincide con el conductor')
            qr = connections['qr'].execute('SELECT id,conductor_id,codigo_hash,fecha_validacion FROM validacion_qr WHERE solicitud_id=%s',(trip_id,)).fetchall()
            if bool(qr) != validation['validado'] or (plan['qr_objetivo'] and not qr) or len(qr)>1:
                raise SeedError('El QR no coincide con bd_qr')
            if qr:
                if qr[0][1] != detail['conductorId'] or qr[0][2] != hashlib.sha256(stored[9].encode('utf-8')).hexdigest():
                    raise SeedError('El conductor o hash del QR no coincide')
                qr_rows.append({'viaje_id':trip_id,'conductor_id':qr[0][1],'fecha_validacion':str(qr[0][3]),'estado_viaje':detail['estado']})
            if plan['reasignar'] and len(assignments)<2:
                raise SeedError('Falta el detalle de reasignacion')
            if detail['estado'] == 'PENDIENTE' and (detail['conductorId'] is not None or assignments or qr):
                raise SeedError('El viaje pendiente contiene una asignacion inesperada')
            state_counts[detail['estado']] += 1
            trip_rows.append({'clave_demo':plan['clave'],**detail,'qr_validado':validation['validado'],'registros_historial':len(history),'asignaciones':len(assignments)})

        for record in config['solicitantes']:
            person=user_map[record['correo']]
            visible=request('GET','/api/traslados',token=tokens[person['id']])
            expected_ids={row['id'] for row in trip_rows if row['solicitanteId']==person['id']}
            if len(expected_ids)!=3 or not expected_ids.issubset({r['id'] for r in visible}) or any(r['solicitanteId']!=person['id'] for r in visible):
                raise SeedError('La cuenta solicitante no ve correctamente sus tres viajes')
        for record in config['conductores']:
            person=user_map[record['correo']]
            visible=request('GET','/api/traslados',token=tokens[person['id']])
            if any(r['conductorId']!=person['id'] for r in visible):
                raise SeedError('La cuenta conductora ve viajes ajenos')

        baseline=json.loads((Path(manifest['backup'])/'filas-antes.json').read_text(encoding='utf-8'))
        verify_previous(connections, baseline)
        manifest['status']='complete'
        if len(set(manifest['viajes'].values()))!=30:
            raise SeedError('Los treinta viajes no tienen identificadores distintos')
        totals={
            'usuario':connections['usuarios'].execute('SELECT count(*) FROM usuario').fetchone()[0],
            'solicitud_traslado':connections['traslados'].execute('SELECT count(*) FROM solicitud_traslado').fetchone()[0],
            'asignacion_viaje':connections['traslados'].execute('SELECT count(*) FROM asignacion_viaje').fetchone()[0],
            'historial_estado':connections['traslados'].execute('SELECT count(*) FROM historial_estado').fetchone()[0],
            'validacion_qr':connections['qr'].execute('SELECT count(*) FROM validacion_qr').fetchone()[0]
        }
        manifest['resumen']={'solicitantes':10,'conductores':6,'administradores':1,'viajes':len(trip_rows),
                             'estados':state_counts,'qr_validados':len(qr_rows),
                             'historiales':sum(r['registros_historial'] for r in trip_rows),
                             'asignaciones':sum(r['asignaciones'] for r in trip_rows),'totales_en_bases':totals}
        if canonical(manifest) != original_manifest:
            save_json(MANIFEST, manifest)
        access_people=[person for person in user_map.values() if person['correo'] in credentials or person['correo'] in ('administrador@belmonte.local','solicitante@belmonte.local','conductor@belmonte.local')]
        write_csv(DATA/'CUENTAS.csv',sorted(access_people,key=lambda p:p['id']),['id','nombre','correo','rol'])
        write_csv(DATA/'TRASLADOS.csv',trip_rows,['clave_demo','id','pasajero','solicitanteId','conductorId','fecha','hora','origen','destino','numeroVuelo','estado','latitudOrigen','longitudOrigen','latitudDestino','longitudDestino','qr_validado','registros_historial','asignaciones'])
        write_csv(DATA/'QR_VALIDADOS.csv',qr_rows,['viaje_id','conductor_id','fecha_validacion','estado_viaje'])
        access=['ACCESOS DE DEMOSTRACION\n','Las cuentas de esta demostracion usan la clave configurada en BELMONTE_SEED_PASSWORD.\n']
        for person in sorted(access_people,key=lambda p:(p['rol'],p['id'])):
            password=credentials.get(person['correo'],admin_password)
            access.append(f"{person['rol']} - {person['nombre']}\nCorreo: {person['correo']}\nContraseña: {password}\n")
        (PRIVATE/'ACCESOS_PRIVADOS.txt').write_text('\n'.join(access),encoding='utf-8-sig')
        summary=manifest['resumen']
        report=['# Datos ficticios de Belmonte — Chile','',f"Fecha base: {manifest['fecha_base']}",'',
            'Se agregaron diez solicitantes y seis conductores con cuentas distintas. Se reutilizó el administrador existente; las cuentas anteriores se conservaron.',
            '',f"Viajes de la carga: {summary['viajes']}. QR validados: {summary['qr_validados']}. Historiales: {summary['historiales']}. Asignaciones: {summary['asignaciones']}.",
            '', '| Estado | Viajes |','|---|---:|']
        report += [f'| {state} | {count} |' for state,count in state_counts.items()]
        report += ['', 'Totales de las bases, incluyendo los registros anteriores conservados:', '', '| Tabla | Registros |','|---|---:|']
        report += [f'| {table} | {count} |' for table,count in totals.items()]
        report += ['', f'Persistencia comprobada directamente en bd_usuarios, bd_traslados y bd_qr. Se verificaron los {len(tokens)} accesos, los tres viajes de cada solicitante nuevo, permisos por cuenta, historial, coordenadas y QR.',
            '', 'CUENTAS.csv, TRASLADOS.csv y QR_VALIDADOS.csv son catálogos sin contraseñas ni códigos QR. Las claves se consultan localmente en PRIVADO/ACCESOS_PRIVADOS.txt.',
            '', 'Los viajes son ficticios. Los vuelos SIM-CL no corresponden a vuelos reales. Las coordenadas son referenciales; no son rutas de navegación calculadas. Las acciones del historial y las validaciones tienen la hora real de la carga, incluso cuando la fecha programada del viaje es anterior.',
            '', 'La carga completa se reconoce por su manifest. Repetirla verifica sin duplicar ni revertir cambios de estado realizados posteriormente desde la app.',
            '', 'Ubicaciones aeroportuarias de referencia:']
        report += [f'- [Fuente geográfica {index}]({url})' for index,url in enumerate(config['fuentes_geograficas'],start=1)]
        (DATA/'RESUMEN_CARGA.md').write_text('\n'.join(report)+'\n',encoding='utf-8')
        print('Persistencia y cuentas verificadas en las tres bases. Registros anteriores conservados.',flush=True)
        print(json.dumps(summary,ensure_ascii=False),flush=True)
        print(f'Escrituras de negocio por API en esta ejecucion: {WRITES}',flush=True)
    finally:
        for connection in connections.values():
            connection.close()


if __name__ == '__main__':
    try:
        main()
    except Exception as error:
        message=str(error) if isinstance(error,SeedError) else type(error).__name__
        print('Carga detenida: '+message,flush=True)
        print('Los datos anteriores se conservan. La carga parcial se puede continuar con el mismo archivo de cuentas.',flush=True)
        sys.exit(1)
