import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.analysis.en.EnglishAnalyzer;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.analysis.core.WhitespaceAnalyzer;
import org.apache.lucene.analysis.core.KeywordAnalyzer;

public class AnalyzerFactory {

    public static Analyzer getAnalyzer(String type) {
        switch (type.toLowerCase()) {
            case "english":
                return new EnglishAnalyzer();
            case "standard":
                return new StandardAnalyzer();
            case "simple":
                return new SimpleAnalyzer();
            case "whitespace":
                return new WhitespaceAnalyzer();
            case "keyword":
                return new KeywordAnalyzer();
            default:
                System.out.println("Unknown analyzer type, defaulting to EnglishAnalyzer");
                return new EnglishAnalyzer();
        }
    }
}
