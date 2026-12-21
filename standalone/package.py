import io, stat, hashlib, pathlib, urllib.request, zipfile
base='https://repo.maven.apache.org/maven2/io/github/junkfood02/youtubedl-android/'
hashes={'library':'579b5fb480892b1abc2b218c2089699d52759cc8d7ba256bf876453f0365faef','ffmpeg':'0a87ffa6cf912b0fe76c1a99b9107f543ee2f247935fae2c71f0822eb7bc5f49'}
with zipfile.ZipFile('build/aligned.apk') as source, zipfile.ZipFile('build/native.apk','w',zipfile.ZIP_DEFLATED) as out:
    for info in source.infolist():
        out.writestr(info,source.read(info))
    for part,sha in hashes.items():
        path=pathlib.Path('../'+part+'.aar')
        if not path.exists():
            path=pathlib.Path('build/'+part+'.aar')
            urllib.request.urlretrieve(base+part+'/0.18.1/'+part+'-0.18.1.aar',path)
        assert hashlib.sha256(path.read_bytes()).hexdigest()==sha
        with zipfile.ZipFile(path) as aar:
            for name in aar.namelist():
                if name.startswith('jni/arm64-v8a/') and name.endswith('.so'):
                    data=aar.read(name)
                    if name.endswith('.zip.so'):
                        with zipfile.ZipFile(io.BytesIO(data)) as archive:
                            links=[i.filename for i in archive.infolist() if stat.S_ISLNK(i.external_attr>>16)]
                            out.writestr('assets/'+name.split('/')[-1]+'.links','\n'.join(links))
                    out.writestr('lib/'+name[4:],data)
                if name=='res/raw/ytdlp':
                    tool=pathlib.Path('../yt-2026.12.12')
                    if not tool.exists():
                        tool=pathlib.Path('build/yt-2026.12.12')
                        urllib.request.urlretrieve('https://github.com/yt-dlp/yt-dlp/releases/download/2026.12.12/yt-dlp',tool)
                    data=tool.read_bytes()
                    if hashlib.sha256(data).hexdigest()!='64dc23fcd1838b1c085d20b4e60c63add7d8847f93348f58f28dc91ddf9a07cf':
                        raise ValueError('yt-dlp checksum mismatch')
                    out.writestr('assets/ytdlp',data)
