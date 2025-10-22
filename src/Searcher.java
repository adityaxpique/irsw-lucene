import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.similarities.Similarity;
import org.apache.lucene.search.*;
import org.apache.lucene.store.*;
import java.io.*;
import java.util.*;

public class Searcher {
    private final IndexSearcher searcher;
    private final Analyzer analyzer;

    public Searcher(String indexDir, String analyzerType) throws IOException {
        Directory dir = FSDirectory.open(new File(indexDir).toPath());
        DirectoryReader reader = DirectoryReader.open(dir);
        searcher = new IndexSearcher(reader);
        analyzer = AnalyzerFactory.getAnalyzer(analyzerType);
    }

    public void searchAllQueries(String queryFile, String outputFile, Similarity similarity) throws Exception {
        searcher.setSimilarity(similarity);
        BufferedReader br = new BufferedReader(new FileReader(queryFile));
        BufferedWriter bw = new BufferedWriter(new FileWriter(outputFile));

        Map<String, Float> boosts = new HashMap<>();
        boosts.put("title", 2.0f);
        boosts.put("content", 1.0f);
        boosts.put("author", 0.5f);
        boosts.put("bib", 0.5f);

        String[] fields = {"title", "content", "author", "bib"};
        MultiFieldQueryParser parser = new MultiFieldQueryParser(fields, analyzer, boosts);

        String line;
        int qid = 1;

        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            Query query = parser.parse(QueryParser.escape(line));
            TopDocs results = searcher.search(query, 1000);

            for (ScoreDoc sd : results.scoreDocs) {
                Document doc = searcher.doc(sd.doc);
                String docId = doc.get("doc_id");
                bw.write(qid + " Q0 " + docId + " 0 " + sd.score + " STANDARD\n");
            }
            qid++;
        }

        br.close();
        bw.close();
        System.out.println("Search completed for all queries.");
    }
}
