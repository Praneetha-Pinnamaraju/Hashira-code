import java.io.*;
import java.math.BigInteger;
import java.util.*;

public class ShamirSecret {

    static class Point {
        BigInteger x;
        BigInteger y;
        Point(BigInteger x, BigInteger y){ this.x=x; this.y=y; }
    }

    // Safe manual parser for this specific JSON format
    public static List<Point> parsePoints(String filename) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;
        int k = 0;
        List<Point> points = new ArrayList<>();

        while ((line = br.readLine()) != null) {
            line = line.trim();
            // Read k
            if (line.startsWith("\"k\"")) {
                k = Integer.parseInt(line.split(":")[1].replaceAll("[,\\s]", ""));
            }
            // Read x,y points
            else if (line.matches("\"\\d+\": \\{")) {
                String xStr = line.split(":")[0].replaceAll("\"", "").trim();
                BigInteger x = new BigInteger(xStr);

                String baseLine = br.readLine().trim();
                String valueLine = br.readLine().trim();

                int base = Integer.parseInt(baseLine.split(":")[1].replaceAll("[\",]", "").trim());
                String value = valueLine.split(":")[1].replaceAll("[\",]", "").trim();
                BigInteger y = new BigInteger(value.toLowerCase(), base);

                points.add(new Point(x, y));
                // Skip the closing brace line
                br.readLine();
            }
        }
        br.close();

        // Store k as first element in list (hack to return it)
        points.add(0, new Point(BigInteger.valueOf(k), BigInteger.ZERO));
        return points;
    }

    public static BigInteger computeSecret(List<Point> points) {
        int k = points.get(0).x.intValue(); // first element stores k
        points.remove(0); // remove it from actual points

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
            BigInteger term = yi.multiply(num).divide(den);
            total = total.add(term);
        }
        return total;
    }

    public static void main(String[] args) {
        try {
            String file1 = args.length > 0 ? args[0] : "test1.json";
            String file2 = args.length > 1 ? args[1] : "test2.json";

            BigInteger secret1 = computeSecret(parsePoints(file1));
            BigInteger secret2 = computeSecret(parsePoints(file2));

            System.out.println("Secret for " + file1 + ": " + secret1);
            System.out.println("Secret for " + file2 + ": " + secret2);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
