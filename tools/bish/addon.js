// Test-only Stremio addon: realistic sample sources that all play one generated clip.
const http = require('http'), fs = require('fs');
const FILE = process.argv[2] || 'clip.mkv', PORT = 7000, BASE = `http://10.0.2.2:${PORT}`;
const GB = 1024 ** 3;
const S = [
  ['Test addon\n4k DV | HDR', 'Sample.Title.2160p.BluRay.REMUX.HEVC.DV.HDR.TrueHD.7.1.Atmos-GRP\n👤 214 💾 22.4 GB ⚙️ SampleTracker', 22.4],
  ['[RD+] Test addon\n4k', 'Sample.Title.2160p.WEB-DL.DDP5.1.HDR10.H.265-GRP\n👤 96 💾 18.1 GB ⚙️ SampleTracker', 18.1],
  ['Test addon\n1080p', 'Sample.Title.1080p.BluRay.x264.DTS-HD.MA.5.1-GRP\n👤 310 💾 7.6 GB ⚙️ SampleTracker', 7.6],
  ['[RD+] Test addon\n1080p', 'Sample.Title.1080p.WEB-DL.DDP5.1.H.265-GRP\n👤 122 💾 4.2 GB ⚙️ SampleTracker', 4.2],
  ['Test addon\n1080p', 'Sample.Title.1080p.WEBRip.AAC.x264-GRP\n👤 58 💾 2.1 GB ⚙️ SampleTracker', 2.1],
  ['Test addon\n720p', 'Sample.Title.720p.WEB-DL.AAC.x264-GRP\n👤 41 💾 1.3 GB ⚙️ SampleTracker', 1.3],
  ['Test addon\nDVDRip', 'Sample.Title.DVDRip.x264-GRP\n👤 9 💾 650 MB ⚙️ SampleTracker', 0.65],
  ['Test addon', 'A source with no release info in its name', 0]
].map(([name, title, gb]) => ({ name, title, url: `${BASE}/clip.mkv`, behaviorHints: gb ? { videoSize: Math.round(gb * GB), filename: title.split('\n')[0] + '.mkv' } : {} }));
const json = (res, o) => { res.writeHead(200, { 'Content-Type': 'application/json', 'Access-Control-Allow-Origin': '*' }); res.end(JSON.stringify(o)); };
http.createServer((req, res) => {
  console.log(req.method, req.url, req.headers.range || '');
  if (req.url.startsWith('/manifest.json')) return json(res, { id: 'org.bish.test', version: '1.0.0', name: 'Test addon', description: 'Sample sources for layout tests', resources: ['stream'], types: ['movie', 'series'], idPrefixes: ['tt'], catalogs: [] });
  if (req.url.startsWith('/stream/')) return json(res, { streams: S });
  if (req.url.startsWith('/clip')) {
    const size = fs.statSync(FILE).size, m = /bytes=(\d+)-(\d*)/.exec(req.headers.range || '');
    const start = m ? +m[1] : 0, end = m && m[2] ? +m[2] : size - 1;
    res.writeHead(m ? 206 : 200, { 'Content-Type': 'video/x-matroska', 'Accept-Ranges': 'bytes', 'Content-Length': end - start + 1, ...(m ? { 'Content-Range': `bytes ${start}-${end}/${size}` } : {}) });
    if (req.method === 'HEAD') return res.end();
    return fs.createReadStream(FILE, { start, end }).on('error', () => res.end()).pipe(res);
  }
  res.writeHead(404); res.end();
}).listen(PORT, () => console.log('addon on', PORT));
