const fs = require('node:fs')
const {version} = require('./src-tauri/tauri.conf.json')
if (process.env.GITHUB_REF_NAME !== `v${version}`) throw Error('version mismatch')
const platforms = {}
for (const [platform, file] of Object.entries({
  'windows-x86_64': 'zyqwq-x64-setup.exe',
  'linux-x86_64': 'zyqwq-x86_64.AppImage',
})) {
  const signature = fs.readFileSync(`out/${file}.sig`, 'utf8').trim()
  if (!signature || !fs.statSync(`out/${file}`).size) throw Error(file)
  platforms[platform] = {signature, url: `https://github.com/Zyqwq2015/zyqwq-releases/releases/download/v${version}/${file}`}
}
if (!fs.statSync('out/zyqwq-universal.apk').size) throw Error('APK missing')
fs.writeFileSync('out/latest.json', JSON.stringify({version, platforms}, null, 2))
