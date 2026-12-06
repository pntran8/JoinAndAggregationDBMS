import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.HashMap;

public class HashBasedAggregation {
    static List<Record> parseLine(String line) {
        List<Record> records = new ArrayList<>();
        for (String piece : line.split("\\.\\.\\.")) {
            piece = piece.trim();
            if (piece.isEmpty()) {
                continue;
            }

            String[] f = piece.split(",");
            String col1 = f[0].trim(); // A01-Rec001
            String col2 = f[1].trim(); // Name001
            String address = f[2].trim();
            int randomV = Integer.parseInt(f[3].trim()); // 0424 -> 424

            records.add(new Record(col1, col2, address, randomV));
        }
        return records;
    }

    static List<Path> listFiles(String folder) throws IOException {
        try (Stream<Path> path = Files.list(Paths.get(folder))) {
            return path.filter(Files::isRegularFile).collect(Collectors.toList());
        }
    }

    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter command:");
        String cmd = sc.nextLine().trim();
        sc.close();

        Pattern p = Pattern.compile(
            "^SELECT\\s+Col2,\\s*(SUM|AVG)\\(RandomV\\)\\s+FROM\\s+(A|B)\\s+GROUP\\s+BY\\s+Col2\\s*;?\\s*$",
            Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(cmd);

        if (!m.matches()) {
            System.out.println("Invalid command.");
            return;
        }

        String func = m.group(1).toUpperCase(); // "SUM" or "AVG"
        String dataset = m.group(2).toUpperCase(); // "A" or "B"
        String folder;
        if (dataset.equals("A")) {
            folder = "Project3Dataset-A";
        } else {
            folder = "Project3Dataset-B";
        }

        long start = System.currentTimeMillis();

        Map<String, long[]> groups = new HashMap<>(); //col2 -> {sum, count}

        for (Path file : listFiles(folder)) {
            try (BufferedReader buffReader = Files.newBufferedReader(file)) {
                String line;
                while ((line = buffReader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    
                    for (Record rec : parseLine(line)) {
                        long[] agg = groups.get(rec.getCol2());
                        if (agg == null) { // this Col2 key not in the groups
                            // make new {sum, count} entry for this group
                            agg = new long[2];
                            groups.put(rec.getCol2(), agg);
                        }

                        //for this record, increase it's running sum by randomV
                        agg[0] += rec.getRandV();
                        
                        //then increase the running count
                        agg[1] += 1;
                    }
                }
            }
        }

        // now need to read dataset B
        StringBuilder output = new StringBuilder();

        for (Map.Entry<String, long[]> entry : groups.entrySet()) {
            long[] agg = entry.getValue(); //get this entry's sum and count
            output.append(entry.getKey()).append(", ");
            if (func.equals("SUM")) {
                output.append(agg[0]); //append the sum
            } else if (func.equals("AVG")) {
                output.append((double)agg[0]/agg[1]); //append the output
            }

            output.append("\n");
        }
        
        long end = System.currentTimeMillis();

        System.out.println(output);
        System.out.println("Execution time: " + (end - start) + " ms.");
        
    }
}
