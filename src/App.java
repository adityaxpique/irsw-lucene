import org.apache.lucene.search.similarities.*;
import java.io.File;

public class App {
    public static void main(String[] args) throws Exception {
        String dataPath = "data/cranfieldDocs/cran.all.1400";
        String indexDir = "index";
        String queryFile = "data/cranfieldDocs/cran.qry";
        String qrelsFile = "data/cranfieldDocs/cranqrel";
        String resultsDir = "results";
        new File(resultsDir).mkdirs();

        String[] analyzers = {"english", "standard"};
        Similarity[] similarities = {
            new BM25Similarity(),
            new ClassicSimilarity(),
            new LMDirichletSimilarity(),
            new LMJelinekMercerSimilarity(0.7f)
        };

        for (String analyzerType : analyzers) {
            Indexer indexer = new Indexer(indexDir, analyzerType);
            indexer.createIndex(dataPath);

            for (Similarity sim : similarities) {
                String simName = sim.getClass().getSimpleName();
                String outputFile = resultsDir + "/" + analyzerType + "_" + simName + "_results.txt";

                System.out.println("\n Running " + simName + " with " + analyzerType + "analyzer");
                Searcher searcher = new Searcher(indexDir, analyzerType);
                searcher.searchAllQueries(queryFile, outputFile, sim);
                Evaluator.computeMAPandRecall(qrelsFile, outputFile);
            }
        }

        System.out.println("\n All experiments complete.");
    }
}
