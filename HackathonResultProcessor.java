import java.util.*;

public class HackathonResultProcessor {

    static class Team {
        int id;
        int score;
        int rank;

        Team(int id, int score) {
            this.id = id;
            this.score = score;
        }
    }

    static class SearchResult {
        int index;      
        int comparisons;

        SearchResult(int index, int comparisons) {
            this.index = index;
            this.comparisons = comparisons;
        }
    }

    static SearchResult linearSearch(Team[] arr, int targetId) {
        int comparisons = 0;
        for (int i = 0; i < arr.length; i++) {
            comparisons++;
            if (arr[i].id == targetId) {
                return new SearchResult(i, comparisons);
            }
        }
        return new SearchResult(-1, comparisons);
    }

    static SearchResult binarySearch(Team[] arr, int targetId) {
        int low = 0, high = arr.length - 1, comparisons = 0;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            comparisons++;
            if (arr[mid].id == targetId) {
                return new SearchResult(mid, comparisons);
            } else if (arr[mid].id < targetId) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return new SearchResult(-1, comparisons);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of teams (N): ");
        int n = Integer.parseInt(sc.nextLine().trim());

        Team[] teams = new Team[n];
        System.out.println("Enter Team_ID and Score for each team (space separated):");
        for (int i = 0; i < n; i++) {
            String[] parts = sc.nextLine().trim().split("\\s+");
            teams[i] = new Team(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
        }

        Team[] rankedTeams = teams.clone();
        Arrays.sort(rankedTeams, (a, b) -> {
            if (b.score != a.score) return b.score - a.score;  
            return a.id - b.id;                                
        });
        for (int i = 0; i < rankedTeams.length; i++) {
            rankedTeams[i].rank = i + 1;   
            }

        System.out.println("\n--- Final Ranking ---");
        System.out.printf("%-6s %-10s %-6s%n", "Rank", "Team_ID", "Score");
        for (Team t : rankedTeams) {
            System.out.printf("%-6d %-10d %-6d%n", t.rank, t.id, t.score);
        }

        Map<Integer, Integer> scoreCount = new TreeMap<>(Collections.reverseOrder());
        for (Team t : teams) {
            scoreCount.merge(t.score, 1, Integer::sum);
        }

        System.out.println("\n--- Scores Shared by Multiple Teams ---");
        boolean anyDuplicate = false;
        for (Map.Entry<Integer, Integer> e : scoreCount.entrySet()) {
            if (e.getValue() > 1) {
                System.out.println("Score " + e.getKey() + " -> " + e.getValue() + " teams");
                anyDuplicate = true;
            }
        }
        if (!anyDuplicate) {
            System.out.println("No duplicate scores found.");
        }

        Team[] idSortedTeams = teams.clone();
        Arrays.sort(idSortedTeams, (a, b) -> a.id - b.id);

        System.out.print("\nEnter number of queries (Q): ");
        int q = Integer.parseInt(sc.nextLine().trim());

        long totalLinearComparisons = 0;
        long totalBinaryComparisons = 0;

        for (int i = 0; i < q; i++) {
            System.out.print("Enter Team_ID to search: ");
            int targetId = Integer.parseInt(sc.nextLine().trim());

            SearchResult linResult = linearSearch(teams, targetId);
            SearchResult binResult = binarySearch(idSortedTeams, targetId);

            totalLinearComparisons += linResult.comparisons;
            totalBinaryComparisons += binResult.comparisons;

            if (linResult.index != -1) {
                Team t = teams[linResult.index];
                System.out.println("Team_ID: " + t.id + ", Score: " + t.score + ", Final Rank: " + t.rank);
            } else {
                System.out.println("Team Not Found");
            }
        }

        System.out.println("\n--- Search Performance Summary ---");
        System.out.println("Total comparisons - Linear Search: " + totalLinearComparisons);
        System.out.println("Total comparisons - Binary Search: " + totalBinaryComparisons);

        if (totalLinearComparisons < totalBinaryComparisons) {
            System.out.println("Linear Search performed better for this input.");
        } else if (totalBinaryComparisons < totalLinearComparisons) {
            System.out.println("Binary Search performed better for this input.");
        } else {
            System.out.println("Both methods performed equally for this input.");
        }

        sc.close();
    }
}
