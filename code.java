import java.io.*;
import java.math.BigInteger;
import java.util.*;

public class ShamirSecret {

    static class Point {
        BigInteger x;
        BigInteger y;
        Point(BigInteger x, BigInteger y){ this.x=x; this.y=y; }
    }

    // Simple manual parser for this specific JSON format
    public static Map<String, Map<String, String>> parseJson(String filename) throws IOException {
        Map<String, Map<String, String>> data = new LinkedHashMap<>();
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;
        String currentKey = null;
        Map<String, String> currentObj = null;

        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.startsWith("\"") && line.contains("\": {")) {
                currentKey = line.split(":")[0].replaceAll("\"", "").trim();
                currentObj = new HashMap<>();
                data.put(currentKey, currentObj);
            } else if (line.contains("\"base\"")) {
                String base = line.split(":")[1].replaceAll("[\",]", "").trim();
                currentObj.put("base", base);
            } else if (line.contains("\"value\"")) {
                String value = line.split(":")[1].replaceAll("[\",]", "").trim();
                currentObj.put("value", value);
            }
        }
        br.close();
        return data;
    }

    public static BigInteger decodeToBigInt(String value, int base) {
        return new BigInteger(value.toLowerCase(), base);
    }

    public static BigInteger computeSecret(List<Point> points, int k) {
        points.sort(Comparator.comparing(p -> p.x));
        List<Point> sub = points.subList(0, k);
        BigInteger total = BigInteger.ZERO;
        for (int i = 0; i < sub.size(); i++) {
            BigInteger xi = sub.get(i).x;
            BigInteger yi = sub.get(i).y;
            BigInteger num = BigInteger.ONE;
            BigInteger den = BigInteger.ONE;
            for (int j = 0; j < sub.size(); j++) {
                if (i == j) continue;
                BigInteger xj = sub.get(j).x;
                num = num.multiply(xj.negate());
                den = den.multiply(xi.subtract(xj));
            }
            BigInteger term = yi.multiply(num).divide(den); // exact division
            total = total.add(term);
        }
        return total;
    }

    public static String processFile(String filename) throws IOException {
        Map<String, Map<String, String>> json = parseJson(filename);
        int k = Integer.parseInt(json.get("keys").get("k"));
        List<Point> points = new ArrayList<>();

        for (String key : json.keySet()) {
            if (key.equals("keys")) continue;
            BigInteger x = new BigInteger(key);
            int base = Integer.parseInt(json.get(key).get("base"));
            String value = json.get(key).get("value");
            BigInteger y = decodeToBigInt(value, base);
            points.add(new Point(x, y));
        }

        return computeSecret(points, k).toString();
    }

    public static void main(String[] args) {
        try {
            String file1 = args.length > 0 ? args[0] : "test1.json";
            String file2 = args.length > 1 ? args[1] : "test2.json";
            System.out.println("Secret for " + file1 + ": " + processFile(file1));
            System.out.println("Secret for " + file2 + ": " + processFile(file2));
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
