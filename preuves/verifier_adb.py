from pathlib import Path
import subprocess, time, xml.etree.ElementTree as E, re, sqlite3, json, shlex
ADB=str(Path.home() / 'Library/Android/sdk/platform-tools/adb')
PKG='ca.uottawa.seg2505.labo6'
P=Path('preuves');results=[]
def adb(*args):
 return subprocess.check_output([ADB,'-s','emulator-5554',*args],timeout=45)
def shell(*args):return adb('shell',*args)
def tap(x,y):shell('input','tap',str(x),str(y))
def fill(x,y,text):
 tap(x,y);shell('input','keyevent','123');shell('input','keyevent',*(['67']*50))
 if text:shell('input','text',shlex.quote(text))
 shell('input','keyevent','4')
def capture(name,expected=None):
 time.sleep(.5)
 shell('uiautomator','dump','/sdcard/lab6.xml')
 xml=shell('cat','/sdcard/lab6.xml');(P/(name+'.xml')).write_bytes(xml)
 root=E.fromstring(xml);text=next(n.get('text') for n in root.iter('node') if n.get('resource-id')==PKG+':id/result')
 if expected:assert expected in text,(name,text)
 (P/(name+'.png')).write_bytes(adb('exec-out','screencap','-p'))
 results.append({'test':name,'affichage':text,'réussi':True});print(name,repr(text),flush=True)
def snapshot(name):
 shell('am','force-stop',PKG)
 data=adb('exec-out','run-as',PKG,'cat','databases/productDB.db'); f=P/(name+'.db');f.write_bytes(data)
 c=sqlite3.connect('file:'+str(f)+'?mode=ro',uri=True)
 rows=c.execute('SELECT _id, productname, SKU FROM products ORDER BY _id').fetchall()
 schema=c.execute("SELECT sql FROM sqlite_master WHERE name='products'").fetchone()[0]
 integrity=c.execute('PRAGMA integrity_check').fetchone()[0]
 report=f'{name}\nExtraction ADB run-as, application arrêtée\n{schema};\nSELECT _id, productname, SKU FROM products ORDER BY _id;\n_id | productname | SKU\n'+''.join(f'{r[0]} | {r[1]} | {r[2]}\n' for r in rows)+f'{len(rows)} ligne(s)\nPRAGMA integrity_check;\n{integrity}\n'
 c.close(); (P/(name+'.txt')).write_text(report);print(report,flush=True);assert integrity=='ok';return rows
def launch():
 shell('am','start','-W','-n',PKG+'/.MainActivity')
 for attempt in range(4):
  shell('uiautomator','dump','/sdcard/lab6.xml')
  if (PKG+':id/productName').encode() in shell('cat','/sdcard/lab6.xml'): return
 raise AssertionError('Interface non disponible après relance')
capture('01_application')
tap(540,822);capture('02_nom_vide','Saisissez le nom')
fill(540,445,'Clavier');tap(540,822);capture('03_sku_invalide','Le SKU doit')
fill(540,654,'1001');tap(540,822);capture('04_ajout','Produit ajouté')
tap(540,822);capture('05_doublon','Ce nom existe déjà')
tap(540,948);capture('06_recherche','Produit trouvé')
rows=snapshot('inspection_apres_ajout');assert len(rows)==1 and rows[0][1:]==('Clavier',1001)
launch();fill(540,445,'Clavier');tap(540,948);capture('07_persistance','SKU : 1001')
tap(540,1074);capture('08_suppression','Produit supprimé')
tap(540,948);capture('09_absent','Aucun produit trouvé')
assert snapshot('inspection_apres_suppression')==[]
launch();fill(540,445,'Clavier');tap(540,948);capture('10_suppression_persistante','Aucun produit trouvé')
# Une apostrophe et des métacaractères SQL restent une valeur de recherche.
fill(540,445,"Clavier'%sOR%s1=1--");tap(540,948);capture('11_requete_parametree','Aucun produit trouvé')
fill(540,445,'Clavier');fill(540,654,'1001');tap(540,822);capture('12_demonstration','Produit ajouté')
rows=snapshot('inspection_demo');assert len(rows)==1 and rows[0][1:]==('Clavier',1001)
launch();fill(540,445,'Clavier');tap(540,948)
(P/'tests.json').write_text(json.dumps(results,ensure_ascii=False,indent=2))
(P/'inspection.txt').write_text('\n'.join((P/(n+'.txt')).read_text() for n in ['inspection_apres_ajout','inspection_apres_suppression','inspection_demo']))
print('TOUS LES TESTS SONT VALIDÉS',flush=True)
