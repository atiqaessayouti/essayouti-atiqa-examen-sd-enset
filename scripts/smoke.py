"""Integration REST via gateway, sur une base de demonstration. Python 3 standard."""
import json, time, urllib.request, urllib.error, os
BASE=os.environ.get('GATEWAY_URL','http://localhost:8080')
B='/api/beneficiaires'; V='/api/virements'; RIB='123456789012345678901234'
def request(path, method='GET', data=None):
    payload=None if data is None else json.dumps(data).encode()
    req=urllib.request.Request(BASE+path,data=payload,method=method,headers={'Content-Type':'application/json'})
    try:
        with urllib.request.urlopen(req,timeout=30) as r: return r.status,json.loads(r.read())
    except urllib.error.HTTPError as e:
        try: body=json.loads(e.read())
        except Exception: body={}
        return e.code,body
def expect(path,method='GET',data=None,status=200):
    code,body=request(path,method,data)
    assert code==status,(method,path,code,body)
    print(f'PASS {method} {path} -> {code}',flush=True);return body
def wait_for(path,predicate,seconds=45):
    until=time.monotonic()+seconds
    while time.monotonic()<until:
        try:
            code,body=request(path)
            if predicate(code,body): return body
        except (OSError,ValueError): pass
        time.sleep(1)
    raise AssertionError('Projection ou service non disponible : '+path)
wait_for(B,lambda c,b:c==200,120);wait_for(V,lambda c,b:c==200,120)
b={'nom':'Test','prenom':'POC','rib':RIB,'type':'PHYSIQUE'}
expect(B,'POST',{**b,'rib':'123'},400)
bid=expect(B,'POST',b,202)['id'];wait_for(B+'/'+bid,lambda c,b:c==200)
expect(B+'/'+bid,'PUT',{**b,'nom':'Test modifie'},202);wait_for(B+'/'+bid,lambda c,b:c==200 and b['nom']=='Test modifie')
v={'beneficiaireId':bid,'ribCompteDebite':RIB,'montant':200,'description':'Test integration','type':'NORMAL'}
expect(V,'POST',{**v,'montant':100},400);expect(V,'POST',{**v,'montant':10001},400)
for state in ['EXECUTED','REJECTED','CANCELED']:
    vid=expect(V,'POST',v,202)['id'];wait_for(V+'/'+vid,lambda c,b:c==200 and b['etat']=='PENDING')
    expect(V+'/'+vid+'/etat','PATCH',{'etat':state},202);wait_for(V+'/'+vid,lambda c,b:c==200 and b['etat']==state)
    expect(V+'/'+vid+'/etat','PATCH',{'etat':'PENDING'},400)
expect(B+'/'+bid,'DELETE',status=202);wait_for(B+'/'+bid,lambda c,b:c==404)
expect(B);expect(V)
if os.environ.get('TEST_CHAT')=='1':
    answer=expect('/api/chat','POST',{'message':'Liste les virements en utilisant MCP.'});assert answer.get('reponse');print(answer['reponse'])
print('Tests REST terminés. Vérifier les traces MCP et les captures séparément.')
