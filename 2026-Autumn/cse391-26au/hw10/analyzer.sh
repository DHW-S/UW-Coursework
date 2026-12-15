
#!/bin/bash

if [ "$#" -eq 0 ]; then
    echo "Usage: ./analyzer.sh LOGFILE [NUM_TO_SHOW]"
    exit 1
fi

file="$1"
num=3

if [ "$#" -eq 2 ]; then
    num="$2"
fi

total=$(wc -l < "$file")
first=$(head -n 1 "$file" | grep -oE '^\[[^]]*\]')
last=$(tail -n 1 "$file" | grep -oE '^\[[^]]*\]')

echo "Processing $total entries..."
echo "Time Range: $first - $last"
echo

success=$(grep -cE '^\[[^]]*\] "[^"]*" 200 ' "$file")
percent=$((success * 100 / total))

echo "$success/$total ($percent%) requests succeeded (200 OKs)"
echo

agents=$(sed -nE 's/^\[[^]]*\] "[^"]*" [0-9]{3} [^ ]+ ("[^"]*"|-) "([^"]*)".*/\2/p' "$file")
regex='\+http[^)]*bot[^)]*\)'

count=$(echo "$agents" | grep -cE "$regex")
percent=$((count * 100 / total))
bots=$(echo "$agents" | grep -oE '\+http.*bot.*\)' | sed 's/^+//; s/)$//')
unique=$(echo "$bots" | grep -v '^$' | sort | uniq | wc -l)

echo "$count/$total ($percent%) requests were made by crawlers"
echo "$unique unique crawlers were detected"
echo

echo "Top $num crawlers:"
echo "$bots" | grep -v '^$' | sort | uniq -c | sort -nr | head -n "$num"
echo

echo "Top $num most-crawled courses:"
grep -oE '^\[[^]]*\] "GET /courses/cse[0-9]{3}[a-zA-Z]?' "$file" | grep -oE 'cse[0-9]{3}[a-zA-Z]?$' | sort | uniq -c | sort -nr | head -n "$num"
