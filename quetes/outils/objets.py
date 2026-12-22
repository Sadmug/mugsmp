import json, re, sys
d = json.load(open(__import__('os').path.join(__import__('os').path.dirname(__import__('os').path.abspath(__file__)),'ids.json'), encoding='utf-8'))
for p in sys.argv[1:]:
    r = re.compile(p)
    m = [i for i in d['items'] if r.search(i)]
    print('##', p, len(m)); print('  ', ' '.join(m[:60]))
