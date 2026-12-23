"""Run after Maven package. Uses a disposable on-disk H2 database."""
import json, socket, subprocess, tempfile, time
from pathlib import Path
from contextlib import contextmanager
from urllib.request import Request, urlopen
from urllib.error import HTTPError

jar = next(Path("target").glob("campus-equipment-lending-*.jar")).resolve()
with socket.socket() as sock:
    sock.bind(("127.0.0.1", 0))
    port = sock.getsockname()[1]
base = f"http://127.0.0.1:{port}/api/"

def call(path, method="GET", body=None, expected=200, mime="application/json"):
    data = body if isinstance(body, bytes) else json.dumps(body).encode() if body is not None else None
    req = Request(base + path, data, {"Content-Type": mime}, method=method)
    try:
        response = urlopen(req, timeout=10)
    except HTTPError as exc:
        response = exc
    with response:
        raw = response.read()
        print(method, path, response.status, flush=True)
        assert response.status == expected, raw
        if expected < 400:
            return json.loads(raw)
        error = json.loads(raw)
        assert set(error) == {"status", "message", "path", "errors"}, error
        assert error["path"] == "/api/" + path.split("?")[0] and error["status"] == expected, error
        assert error["message"] and isinstance(error["errors"], dict), error
        return error["errors"]

@contextmanager
def running(folder):
    proc = subprocess.Popen(["java", "-jar", str(jar), f"--server.port={port}",
                             "--server.address=127.0.0.1", "--spring.datasource.url=jdbc:h2:file:./check",
                             "--spring.datasource.username=sa", "--spring.datasource.password="], cwd=folder)
    try:
        for _ in range(90):
            if proc.poll() is not None:
                raise RuntimeError("Server stopped")
            try:
                with urlopen(base + "profiles", timeout=2):
                    break
            except OSError:
                time.sleep(1)
        else:
            raise TimeoutError("Startup")
        yield
    finally:
        if proc.poll() is None:
            proc.terminate()
            proc.wait(timeout=30)

def check_page(route, records, page=0, size=10, defaults=False):
    query = "&" if "?" in route else "?"
    url = route if defaults else f"{route}{query}page={page}&size={size}"
    result = call(url)
    pages = (len(records) + size - 1) // size
    assert result == dict(content=records[page*size:(page+1)*size], page=page, size=size,
                          totalElements=len(records), totalPages=pages,
                          first=not records or page == 0, last=page + 1 >= pages), result


with tempfile.TemporaryDirectory() as folder:
    with running(folder):
        desk = dict(deskName="Media Lab Lending Desk", email="media-desk@example.test",
                    equipmentSummary="Camera and audio equipment", tags=["media"])
        profile = call("profiles", "POST", desk, 201)
        owner = profile["id"]
        item = dict(assetName="Camera CAM-014", description="Mirrorless camera kit with battery and bag",
                    tags=["camera"], ownerId=owner)
        camera = call("listings", "POST", item, 201)
        assert profile == dict(desk, id=owner) and camera == dict(item, id=camera["id"])
        by_owner = "listings/by-owner/"
        check_page(by_owner + str(owner), [camera])
        call(by_owner + "99999", expected=404)
        assert "ownerId" in call(by_owner + "0", expected=400)
        call("profiles", "POST", dict(desk, email=desk["email"].upper()), 409)
        call("listings", "POST", dict(item, ownerId=99999), 404)
        for value in (0, -1, 1.5, "1"):
            call("listings", "POST", dict(item, ownerId=value), 400)
        for value in ("invalid", " ", "a"*255+"@test.org"):
            call("profiles", "POST", dict(desk, email=value), 400)
        saved = {}
        for route, original, body, name, desc in [
            ("profiles", profile, desk, "deskName", "equipmentSummary"),
            ("listings", camera, item, "assetName", "description")]:
            path = f"{route}/{original['id']}"
            tag = body["tags"][0]
            assert call(path) == original
            check_page(route, [original], defaults=True)
            check_page(route + "/search?tag=%20" + tag.upper() + "%20", [original])
            check_page(route + "/search?tag=" + tag[:3], [], 7)
            for query in ("page=-1", "size=0", "size=101", "page=abc", "size=1.5"):
                assert query.split("=")[0] in call(route+"?"+query, expected=400)
            for query in ("", "?tag=%20", "?tag=" + "a"*41):
                assert "tag" in call(route + "/search" + query, expected=400)
            for bad in ("0", "-1", "abc"):
                assert "id" in call(route + "/" + bad, expected=400)
            call(route + "/99999", expected=404)
            call(route, "POST", b"{", 400)
            call(route, "POST", body, 415, "text/plain")
            call(path, "DELETE", expected=405)
            call(path, "PUT", {}, 400)
            call(path, "PATCH", {"id": 88}, 400)
            for key in body:
                assert key in call(path, "PATCH", {key: None}, 400)
                missing = {k: v for k, v in body.items() if k != key}
                assert key in call(route, "POST", missing, 400)
            for key, value in [(name, " a "), (name, "x"*101), (desc, " abcd "),
                               (desc, "x"*1001), ("tags", [" "]), ("tags", [None]),
                               ("tags", ["a"]*11), ("tags", ["x"*41])]:
                assert call(path, "PATCH", {key: value}, 400)
                assert call(path, "PUT", {**body, key: value}, 400)
                assert call(route, "POST", {**body, key: value}, 400)
            assert call(path, "PATCH", {}) == original
            assert call(path, "PATCH", {"tags": []}) == dict(original, tags=[])
            full = {**body, name: " AB ", desc: " 12345 ", "tags": [" Camera ", "CAMERA"]}
            changed = call(path, "PUT", full)
            assert changed == {**original, name: "AB", desc: "12345", "tags": ["camera"]}
            limit = {name: "a"*100, desc: "b"*1000, "tags": ["x"*40] + list("abcdefghi")}
            assert call(path, "PATCH", limit)[name] == limit[name]
            assert call(path, "PUT", full) == changed
            saved[path] = call(path, "PATCH", {desc: "Changed summary"})
            assert saved[path] == {**changed, desc: "Changed summary"}
        desks = [saved[f"profiles/{owner}"]]
        items = [saved[f"listings/{camera['id']}"]]
        for i in range(4):
            tags = ["other"] if i == 1 else ["camera"]
            desks.append(call("profiles", "POST", dict(desk, email=f"d{i}@example.test", tags=tags), 201))
            items.append(call("listings", "POST", dict(item, tags=tags,
                              ownerId=desks[1]["id"] if i == 1 else owner), 201))
        call(f"profiles/{owner}", "PATCH", dict(deskName="Rollback", email=desks[1]["email"].upper()), 409)
        call(f"listings/{camera['id']}", "PATCH", dict(assetName="Rollback", ownerId=99999), 404)
        for path, value in saved.items():
            assert call(path) == value
        check_page(by_owner + str(desks[-1]["id"]), [])
        for route, rows in [("profiles", desks), ("listings", items),
                            ("profiles/search?tag=CaMeRa", [d for d in desks if "camera" in d["tags"]]),
                            ("listings/search?tag=CAMERA", [i for i in items if "camera" in i["tags"]]),
                            (by_owner + str(owner), [i for i in items if i["ownerId"] == owner])]:
            for index in (0, 1, 2, 9):
                check_page(route, rows, index, 2)
            check_page(route, rows, 0, 100)
        path = f"listings/{camera['id']}"
        saved[path] = call(path, "PATCH", {"ownerId": desks[-1]["id"]})
        check_page(by_owner + str(desks[-1]["id"]), [saved[path]])
    with running(folder):
        for path, expected in saved.items():
            assert call(path) == expected
    print("Lab 03 HTTP and restart checks passed")
