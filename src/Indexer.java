import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.*;
import org.apache.lucene.store.*;
import java.io.*;

public class Indexer {
    private final IndexWriter writer;

    public Indexer(String indexDir, String analyzerType) throws IOException {
        Directory dir = FSDirectory.open(new File(indexDir).toPath());
        Analyzer analyzer = AnalyzerFactory.getAnalyzer(analyzerType);
        IndexWriterConfig config = new IndexWriterConfig(analyzer);
        config.setOpenMode(IndexWriterConfig.OpenMode.CREATE);
        writer = new IndexWriter(dir, config);
    }

    public void createIndex(String docsPath) throws IOException {
        File file = new File(docsPath);
        if (!file.exists()) {
            System.out.println("File not found-" + docsPath);
            return;
        }

        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files == null || files.length == 0) {
                System.out.println("No documents found in-" + docsPath);
                return;
            }
            for (File f : files) {
                String content = new String(java.nio.file.Files.readAllBytes(f.toPath()));
                indexSingleDoc(f.getName(), "", "", "", content);
            }
        } else {
            System.out.println("Parsing Cranfield dataset-");
            String text = new String(java.nio.file.Files.readAllBytes(file.toPath()));
            String[] rawDocs = text.split("\\.I ");

            int count = 0;
            for (String rawDoc : rawDocs) {
                if (rawDoc.trim().isEmpty()) continue;

                String docId = rawDoc.split("\\n")[0].trim();
                String title = extractSection(rawDoc, ".T", ".A");
                String author = extractSection(rawDoc, ".A", ".B");
                String bib = extractSection(rawDoc, ".B", ".W");
                String content = extractSection(rawDoc, ".W", null);

                indexSingleDoc(docId, title, author, bib, content);
                count++;
            }
            System.out.println("Indexed" + count + " documents from Cranfield collection.");
        }

        writer.close();
    }

    private void indexSingleDoc(String id, String title, String author, String bib, String content) throws IOException {
        Document doc = new Document();
        doc.add(new StringField("doc_id", id, Field.Store.YES));
        doc.add(new TextField("title", title, Field.Store.YES));
        doc.add(new TextField("author", author, Field.Store.YES));
        doc.add(new TextField("bib", bib, Field.Store.YES));
        doc.add(new TextField("content", content, Field.Store.YES));
        writer.addDocument(doc);
    }

    private String extractSection(String text, String startTag, String endTag) {
        int start = text.indexOf(startTag);
        if (start == -1) return "";
        start += startTag.length();

        int end = (endTag != null) ? text.indexOf(endTag, start) : text.length();
        if (end == -1) end = text.length();

        return text.substring(start, end).trim();
    }
}
