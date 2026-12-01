import json
import threading
import urllib.request
import urllib.error
from concurrent.futures import ThreadPoolExecutor

URL = "http://localhost:8080/permanencias/entrada"
N = 10
barreira = threading.Barrier(N)   # todas as threads esperam aqui e disparam juntas

def entrar(i):
    corpo = json.dumps({
        "licensePlate": f"TST{i:04d}",
        "make": "Honda", "model": "CG", "type": "MOTO"
    }).encode()
    req = urllib.request.Request(URL, data=corpo, method="POST",
                                 headers={"Content-Type": "application/json"})
    barreira.wait()
    try:
        with urllib.request.urlopen(req) as r:
            return r.status, json.loads(r.read()).get("vacancyName")
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read()).get("message")

with ThreadPoolExecutor(max_workers=N) as pool:
    for status, info in pool.map(entrar, range(1, N + 1)):
        print(status, info)