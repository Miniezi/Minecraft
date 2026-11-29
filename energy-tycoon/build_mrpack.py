"""Resolve Modrinth dependencies and build a Prism-compatible mrpack."""
import json, hashlib, pathlib, urllib.request, urllib.parse, urllib.error, zipfile
ROOT=pathlib.Path(__file__).resolve().parent
MC="1.21.1"
LOADER="neoforge"
NEO="21.1.249"
def api(path, **query):
    url="https://api.modrinth.com/v2/"+path
    if query: url+="?"+urllib.parse.urlencode(query)
    req=urllib.request.Request(url,headers={"User-Agent":"Miniezi/EnergyTycoon (github.com/Miniezi/Minecraft)"})
    try:
        with urllib.request.urlopen(req,timeout=60) as r: return json.load(r)
    except urllib.error.HTTPError as e:
        raise RuntimeError(f"Modrinth {e.code}: {url}") from e
cfg=json.loads((ROOT/"pack-settings.json").read_text(encoding="utf-8"))
files={}
chosen={}
visiting=set()
def resolve(project, client=False, pin=None, shader=False):
    p=api("project/"+project)
    key=p["id"]
    client=client or p.get("server_side")=="unsupported"
    if p["slug"] in cfg["excluded"]: raise RuntimeError("Excluded dependency: "+p["slug"])
    if key in chosen:
        if pin and chosen[key]!=pin: raise RuntimeError("Version conflict: "+p["slug"])
        if not client and files[key]["env"]["server"]=="unsupported": raise RuntimeError("Side conflict: "+p["slug"])
        return
    if key in visiting: return
    visiting.add(key)
    versions=([api("version/"+pin)] if pin else api("project/"+key+"/version",game_versions=json.dumps([MC]),loaders=json.dumps(["iris" if shader else LOADER])))
    versions=[v for v in versions if MC in v["game_versions"] and ("iris" if shader else LOADER) in v["loaders"]]
    if not versions: raise RuntimeError("No compatible version: "+p["slug"])
    v=next((v for v in versions if v["version_type"]=="release"),versions[0])
    f=next((f for f in v["files"] if f["primary"]),v["files"][0])
    chosen[key]=v["id"]
    files[key]={"path":("shaderpacks/" if shader else "mods/")+f["filename"],"hashes":{k:f["hashes"][k] for k in ("sha1","sha512")},"downloads":[f["url"]],"fileSize":f["size"],"env":{"client":"required","server":"unsupported" if client else "required"}}
    for d in v["dependencies"]:
        if d["dependency_type"]!="required": continue
        pid=d.get("project_id")
        if not pid and d.get("version_id"): pid=api("version/"+d["version_id"])["project_id"]
        if not pid: raise RuntimeError("Unresolved dependency: "+str(d))
        resolve(pid,client,d.get("version_id"))
    visiting.remove(key)
    print(p["slug"],v["version_number"],flush=True)
for p in cfg["mods"]: resolve(p)
for p in cfg["client"]: resolve(p,True)
for p in cfg["shaders"]: resolve(p,True,shader=True)
paths=[f["path"] for f in files.values()]
if len(paths)!=len(set(paths)): raise RuntimeError("Duplicate filenames")
index={"formatVersion":1,"game":"minecraft","versionId":"0.4-alpha","name":"Energy Tycoon Core Alpha","dependencies":{"minecraft":MC,"neoforge":NEO},"files":list(files.values())}
jars=list((ROOT/"core/build/libs").glob("*.jar"))
jars=[j for j in jars if not j.name.endswith(("-sources.jar","-javadoc.jar"))]
if len(jars)!=1: raise RuntimeError("Expected one compiled Core JAR")
out=ROOT/"dist";out.mkdir(exist_ok=True)
with zipfile.ZipFile(out/"Energy-Tycoon.mrpack","w",zipfile.ZIP_DEFLATED) as z:
    z.writestr("modrinth.index.json",json.dumps(index,indent=2))
    z.write(jars[0],"overrides/mods/"+jars[0].name)
    for folder in ("overrides","server-overrides","client-overrides"):
        for p in (ROOT/folder).rglob("*"):
            if p.is_file(): z.write(p,p.relative_to(ROOT).as_posix())
(out/"mod-lock.json").write_text(json.dumps(chosen,indent=2))
