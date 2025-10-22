import java.io.*;

public class Evaluator {
    public static void computeMAPandRecall(String qrelsFile, String resultsFile) {
        try {
            Process process = Runtime.getRuntime().exec(
                "./trec_eval/trec_eval -m map -m recall " + qrelsFile + " " + resultsFile
            );

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            System.out.println("TREC EVAL (" + resultsFile + "):");
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            process.waitFor();
        } catch (Exception e) {
            System.err.println("Error running trec_eval: " + e.getMessage());
        }
    }
}
