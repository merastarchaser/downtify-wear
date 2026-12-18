#!/usr/bin/env python3
"""UI checks restricted to the isolated Wear emulator; never a physical watch."""
import json
import pathlib
import re
import sqlite3
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

ADB = '/Users/astrophel/Library/Android/sdk/platform-tools/adb'
SERIAL = 'emulator-5580'
PACKAGE = 'com.henriquesebastiao.downtify.wear'


def adb(*args):
    return subprocess.check_output([ADB, '-s', SERIAL, *args], timeout=30)


def screen():
    for attempt in range(2):
        try:
            adb('shell', 'uiautomator', 'dump', '/data/local/tmp/downtify-ui.xml')
            return ET.fromstring(adb('shell', 'cat', '/data/local/tmp/downtify-ui.xml'))
        except subprocess.CalledProcessError:
            if attempt: raise
            time.sleep(1)


def swipe(direction):
    coordinates = {'up':['233','360','233','140','400'], 'down':['233','140','233','360','400'], 'back':['10','233','420','233','500']}
    adb('shell','input','swipe',*coordinates[direction]);time.sleep(.7)


def tap(text):
    for _ in range(12):
        for node in screen().iter('node'):
            if node.get('text') == text or node.get('content-desc') == text:
                x1,y1,x2,y2 = map(int,re.findall(r'\d+',node.get('bounds')))
                x,y=(x1+x2)//2,(y1+y2)//2
                if y1>=50 and y2<420 and (x-233)**2+(y-233)**2<205**2:
                    adb('shell','input','tap',str(x),str(y));time.sleep(.8);return
        swipe('up')
    raise RuntimeError('Control not found: '+text)


def shot(path):
    path=pathlib.Path(path);path.parent.mkdir(parents=True,exist_ok=True)
    path.write_bytes(adb('exec-out','screencap','-p'));print(path,flush=True)


def root_app():
    adb('shell','am','force-stop',PACKAGE)
    adb('shell','am','start','-f','0x14000000','-n',PACKAGE+'/.MainActivity');time.sleep(3)
    if any(n.get('content-desc')=='Opciones del reproductor' for n in screen().iter('node')):
        adb('shell','input','keyevent','4');time.sleep(.8)
    assert any(n.get('content-desc')=='Home' for n in screen().iter('node')), 'Main tabs did not appear'


def library_db():
    folder=pathlib.Path('/private/tmp/downtify-v2-db');folder.mkdir(exist_ok=True)
    for name in ['downtify.db','downtify.db-wal','downtify.db-shm']:
        try: (folder/name).write_bytes(adb('exec-out','run-as',PACKAGE,'cat','databases/'+name))
        except subprocess.CalledProcessError: pass
    db=sqlite3.connect(folder/'downtify.db')
    return {'collections':list(db.execute('select type,refId from offline_collections order by type,refId')), 'files':list(db.execute('select trackId,bytes from offline_files order by trackId'))}


if __name__=='__main__':
    action=sys.argv[1]
    if action=='tap': tap(sys.argv[2])
    elif action=='swipe': swipe(sys.argv[2])
    elif action=='shot': shot(sys.argv[2])
    elif action=='root': root_app()
    elif action=='back': adb('shell','input','keyevent','4');time.sleep(.6)
    elif action=='cold':
        adb('shell','am','force-stop',PACKAGE);adb('shell','am','start','-n',PACKAGE+'/.MainActivity');time.sleep(2)
    elif action=='inspect':
        for node in screen().iter('node'):
            value=node.get('text') or node.get('content-desc')
            if value: print(value,node.get('bounds'))
    elif action=='librarydb': print(json.dumps(library_db(),indent=2))
    elif action=='media': print(adb('shell','dumpsys','media_session').decode())
    elif action=='home': adb('shell','input','keyevent','3')
    elif action=='offline': adb('shell','svc','wifi','disable');adb('shell','svc','data','disable')
    elif action=='online': adb('shell','svc','wifi','enable')
    else: raise SystemExit('Unknown action: '+action)
