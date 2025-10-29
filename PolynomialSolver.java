import org.json.JSONObject;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.math.BigInteger;

public class PolynomialSolver {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Please provide the path to JSON file as argument.");
            return;
        }
        try {
            String filePath = args[0];
            String jsonData = new String(Files.readAllBytes(Paths.get(filePath)));

            JSONObject json = new JSONObject(jsonData);
            JSONObject keys = json.getJSONObject("keys");
            int k = keys.getInt("k");

            List<Integer> xs = new ArrayList<>();
            List<Double> ys = new ArrayList<>();

            for (String key : json.keySet()) {
                if (key.equals("keys")) continue;
                if (xs.size() >= k) break;

                JSONObject obj = json.getJSONObject(key);
                int base = Integer.parseInt(obj.getString("base"));
                String value = obj.getString("value");
                double y = new BigInteger(value, base).doubleValue();

                xs.add(Integer.parseInt(key));
                ys.add(y);
            }

            int m = k - 1;
            double[][] A = new double[k][k];
            double[] B = new double[k];

            for (int i = 0; i < k; i++) {
                double x = xs.get(i);
                B[i] = ys.get(i);
                for (int j = 0; j < k; j++) {
                    A[i][j] = Math.pow(x, m - j);
                }
            }

            double[] coeff = gaussianElimination(A, B);

            System.out.println("Polynomial coefficients:");
            for (int i = 0; i < coeff.length; i++)
                System.out.printf("a%d = %.2f\n", i, coeff[i]);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static double[] gaussianElimination(double[][] A, double[] B) {
        int n = B.length;
        for (int i = 0; i < n; i++) {
            double factor = A[i][i];
            for (int j = 0; j < n; j++) A[i][j] /= factor;
            B[i] /= factor;

            for (int k = 0; k < n; k++) {
                if (k == i) continue;
                double ratio = A[k][i];
                for (int j = 0; j < n; j++)
                    A[k][j] -= ratio * A[i][j];
                B[k] -= ratio * B[i];
            }
        }
        return B;
    }
}
