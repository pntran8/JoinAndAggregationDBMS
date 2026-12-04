import java.util.List;
import java.io.IOException;
import java.util.ArrayList;
import java.nio.file.*;
import java.util.stream.*;
import java.io.BufferedReader;

public class NestedLoopJoin {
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
        String cmd = "SELECT count(*) FROM A, B WHERE A.RandomV > B.RandomV";
        System.out.println(cmd + ":");
        String datasetA = "Project3Dataset-A";
        String datasetB = "Project3Dataset-B";
        long countOutput = 0;
        long start = System.currentTimeMillis();

        List<Path> filesB = listFiles(datasetB);

        // load one A file into memory, 
        // then scan all of B against it
        for (Path fileA : listFiles(datasetA)) {
            List<Record> blockA = new ArrayList<>();
            try (BufferedReader brA = Files.newBufferedReader(fileA)) {
                String line;
                while ((line = brA.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    blockA.addAll(parseLine(line));
                }
            }

            for (Path fileB : filesB) {
                try (BufferedReader brB = Files.newBufferedReader(fileB)) {
                    String line;
                    while ((line = brB.readLine()) != null) {
                        if (line.isBlank()) {
                            continue;
                        }
                        for (Record b : parseLine(line)) {
                            for (Record a : blockA) {
                                if (a.getRandV() > b.getRandV()) {
                                    countOutput++;
                                }
                            }
                        }
                    }
                }
            }
        }
        
        long end = System.currentTimeMillis();

        System.out.println("Count is: " + countOutput);
        System.out.println("Execution time: " + (end - start) + " ms.");
        
    }
}
