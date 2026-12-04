import java.util.List;
import java.io.IOException;
import java.util.ArrayList;
import java.nio.file.*;
import java.util.stream.*;
import java.io.BufferedReader;


public class HashJoin {
    static final int NUM_BUCKETS = 50;

    static int hash(int key) {
        return Math.floorMod(key, NUM_BUCKETS);
    }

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
        String cmd = "SELECT A.Col1, A.Col2, B.Col1, B.Col2 FROM A, B WHERE A.RandomV = B.RandomV";
        String datasetA = "Project3Dataset-A";
        String datasetB = "Project3Dataset-B";

        long start = System.currentTimeMillis();
        List<List<Record>> hashTable = new ArrayList<>();

        for (int i = 0; i < NUM_BUCKETS; i++) {
            hashTable.add(new ArrayList<>()); //50 buckets in the hash table
            // instantiate it now
        }

        // go through dataset A and for every record,
        // put it in the hash table
        // unsorted
        for (Path file : listFiles(datasetA)) {
            try (BufferedReader buffReader = Files.newBufferedReader(file)) {
                String line;
                while ((line = buffReader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    for (Record recA : parseLine(line)) {
                        hashTable.get(hash(recA.getRandV())).add(recA);
                    }
                }
            }
        }

        // now need to read dataset B
        StringBuilder output = new StringBuilder();

        for (Path file : listFiles(datasetB)) {
            try (BufferedReader buffReader = Files.newBufferedReader(file)) {
                String line;
                while ((line = buffReader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    for (Record recB : parseLine(line)) {
                        // get the bucket for this recB
                        List<Record> bucket = hashTable.get(hash(recB.getRandV()));
                        for (Record a : bucket) {
                            if (a.getRandV() == recB.getRandV()) {
                                output.append(a.getCol1()).append(", ").append(a.getCol2()).append(", ").append(recB.getCol1()).append(", ").append(recB.getCol2()).append("\n");
                            }
                        }
                    }
                }
            }
        }
        long end = System.currentTimeMillis();

        System.out.println(output);
        System.out.println(cmd + ":");
        System.out.println("Execution time: " + (end - start) + " ms.");
        
    }

}
