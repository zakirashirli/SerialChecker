import java.io.*;
import java.util.*;

public class SerialChecker {
    static class Operation {
        int transaction;
        long time;
        boolean write;
        String item;

        Operation(int transaction, String line) {
            this.transaction = transaction;
            int comma = line.indexOf(',');
            int start = line.indexOf('(');
            time = Long.parseLong(line.substring(0, comma).trim());
            write = line.substring(comma + 1, start).trim().equalsIgnoreCase("WRITE");
            item = line.substring(start + 1, line.lastIndexOf(')')).trim();
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        List<Operation> operations = new ArrayList<>();
        List<Set<Integer>> graph = new ArrayList<>();
        String line;
        while ((line = input.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) break;
            if (line.equals("T")) {
                graph.add(new HashSet<>());
            } else {
                operations.add(new Operation(graph.size() - 1, line));
            }
        }

        operations.sort(Comparator.comparingLong(op -> op.time));
        int[] incoming = new int[graph.size()];
        Map<String, List<Operation>> history = new HashMap<>();
        for (Operation current : operations) {
            List<Operation> previous = history.computeIfAbsent(current.item, k -> new ArrayList<>());
            for (Operation earlier : previous) {
                if (earlier.transaction == current.transaction) continue;
                if (!earlier.write && !current.write) continue;
                // Count each dependency once, even if several operations conflict.
                if (graph.get(earlier.transaction).add(current.transaction)) {
                    incoming[current.transaction]++;
                }
            }
            
            if (current.write) previous.clear();
            previous.add(current);
        }

        Queue<Integer> ready = new ArrayDeque<>();
        for (int i = 0; i < incoming.length; i++) {
            if (incoming[i] == 0) ready.add(i);
        }
        int processed = 0;
        while (!ready.isEmpty()) {
            int transaction = ready.remove();
            processed++;
            for (int next : graph.get(transaction)) {
                if (--incoming[next] == 0) ready.add(next);
            }
        }
        System.out.println(processed == graph.size() ? 1 : 0);
    }
}
