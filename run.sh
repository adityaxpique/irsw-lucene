#!/bin/bash
set -e

SRC_DIR="src"
CLASS_DIR="classes"
LIB_DIR="lib"
MAIN_CLASS="Main"
RESULTS_DIR="results"
QREL_FILE="data/cranfieldDocs/cranqrel"
TREC_PATH="trec_eval-9.0.7/trec_eval"
# TREC_PATH="trec_eval/trec_eval"

echo "Compiling Lucene project..."
mkdir -p "$CLASS_DIR"
javac -cp "$LIB_DIR/*" -d "$CLASS_DIR" "$SRC_DIR"/*.java

echo "🏃 Running project..."
java -cp "$CLASS_DIR:$LIB_DIR/*" "$MAIN_CLASS"

if [ -f "$TREC_PATH" ]; then
    echo ""
    echo "Running TREC Eval for all results..."
    echo "------------------------------------------------------------"
    printf "%-30s %-15s %-15s\n" "Result File" "MAP" "Recall"
    echo "------------------------------------------------------------"

    for file in $RESULTS_DIR/*.txt; do
        MAP=$($TREC_PATH -m map "$QREL_FILE" "$file" | awk '{print $3}')
        RECALL=$($TREC_PATH -m recall "$QREL_FILE" "$file" | awk '{print $3}')
        printf "%-30s %-15s %-15s\n" "$(basename "$file")" "$MAP" "$RECALL"
    done

    echo "All evaluations complete."
else
    echo "TREC Eval not found."
fi
