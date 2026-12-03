"""Create and download an all-module project. Start the generator first."""
import json, re, urllib.request, http.cookiejar
from pathlib import Path
base="http://127.0.0.1:8080"
jar=http.cookiejar.CookieJar()
client=urllib.request.build_opener(urllib.request.HTTPCookieProcessor(jar))
html=client.open(base).read().decode()
# Thymeleaf renders the CSRF meta values into the HTML.
def meta(name):
    match=re.search(r'<meta[^>]*name="'+name+r'"[^>]*content="([^"]+)"',html)
    if not match: raise RuntimeError("CSRF metadata missing")
    return match.group(1)
headers={"Content-Type":"application/json",meta("_csrf_header"):meta("_csrf")}
def post(path,value):
    req=urllib.request.Request(base+path,data=json.dumps(value).encode(),headers=headers,method="POST")
    return json.load(client.open(req))
build=post("/api/builds",{"projectName":"demo-store","packageName":"com.example.store","modules":["checkout","admin"]})
job=post(f"/api/builds/{build['id']}/generate",{})
if job["status"]!="SUCCEEDED": raise RuntimeError(job)
with client.open(f"{base}/api/builds/{build['id']}/zip") as response:
    Path("demo-store.zip").write_bytes(response.read())
print("Downloaded demo-store.zip. Unzip it, run mvn spring-boot:run, and visit 127.0.0.1:8081.")
