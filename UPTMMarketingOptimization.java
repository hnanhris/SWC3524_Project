import java.util.*;

public class UPTMMarketingOptimization 
{

    // Cost Matrix (Adjacency Matrix)
    static int[][] costMatrix = 
    {
        {0, 15, 25, 35},
        {15, 0, 30, 28},
        {25, 30, 0, 20},
        {35, 28, 20, 0}
    };

    // Location names
    static String[] locations = {"UPTM", "City B", "City C", "City D"};

    // Global helpers for backtracking and divide & conquer
    static int bestBacktrackingCost;
    static String bestBacktrackingPath;

    static int bestDivideCost;
    static String bestDividePath;

    // -----------------------------
    // Validation
    // -----------------------------
    public static boolean validateMatrix(int[][] dist) 
    {
        if (dist == null || dist.length == 0) 
        {
            return false;
        }

        int n = dist.length;
        for (int i = 0; i < n; i++) 
        {
            if (dist[i] == null || dist[i].length != n) 
            {
                return false;
            }
        }

        for (int i = 0; i < n; i++) 
        {
            if (dist[i][i] != 0) 
            {
                return false;
            }
            for (int j = 0; j < n; j++) 
            {
                if (dist[i][j] < 0) 
                {
                    return false;
                }
                if (dist[i][j] != dist[j][i]) 
                {
                    return false;
                }
            }
        }

        return true;
    }

    
    
    
    // -----------------------------
    // Hanan's Part
    // Greedy TSP
    // -----------------------------
    public static String greedyMCOP(int[][] dist) 
    {
        if (!validateMatrix(dist)) {
            return "Greedy Route: Invalid cost matrix";
        }

        int n = dist.length;
        boolean[] visited = new boolean[n];
        StringBuilder route = new StringBuilder();

        int current = 0;
        int totalCost = 0;
        visited[current] = true;
        route.append(locations[current]);

        for (int step = 1; step < n; step++) {
            int nextCity = -1;
            int minCost = Integer.MAX_VALUE;

            for (int i = 0; i < n; i++) {
                if (!visited[i] && dist[current][i] < minCost) {
                    minCost = dist[current][i];
                    nextCity = i;
                }
            }

            visited[nextCity] = true;
            totalCost += minCost;
            route.append(" -> ").append(locations[nextCity]);
            current = nextCity;
        }

        totalCost += dist[current][0];
        route.append(" -> ").append(locations[0]);

        return "Greedy Route: " + route.toString() + " | Total Cost: " + totalCost;
    }

    
    
    // -----------------------------
    // Ain's Part 
    // Dynamic Programming TSP
    // -----------------------------
    public static String dynamicProgrammingMCOP(int[][] dist) 
    {
        if (!validateMatrix(dist)) 
        {
            return "Dynamic Programming Route: Invalid cost matrix";
        }

        int n = dist.length;
        int VISITED_ALL = (1 << n) - 1;
        int[][] memo = new int[n][1 << n];
        String[][] paths = new String[n][1 << n];

        for (int i = 0; i < n; i++) 
        {
            Arrays.fill(memo[i], -1);
        }

        int minCost = dynamicProgrammingMCOPHelper(0, 1, dist, memo, VISITED_ALL, paths);
        String route = paths[0][1];

        return "Dynamic Programming Route: " + route + " | Total Cost: " + minCost;
    }

    private static int dynamicProgrammingMCOPHelper(int pos, int mask, int[][] dist,
                                                    int[][] memo, int VISITED_ALL, String[][] paths) 
    {
        if (mask == VISITED_ALL) 
        {
            paths[pos][mask] = locations[pos] + " -> " + locations[0];
            return dist[pos][0];
        }

        if (memo[pos][mask] != -1) 
        {
            return memo[pos][mask];
        }

        int ans = Integer.MAX_VALUE;
        String bestPath = "";

        for (int city = 0; city < dist.length; city++) 
        {
            if ((mask & (1 << city)) == 0) 
            {
                int newCost = dist[pos][city]
                        + dynamicProgrammingMCOPHelper(city, mask | (1 << city), dist, memo, VISITED_ALL, paths);

                if (newCost < ans) 
                {
                    ans = newCost;
                    bestPath = locations[pos] + " -> " + paths[city][mask | (1 << city)];
                }
            }
        }

        memo[pos][mask] = ans;
        paths[pos][mask] = bestPath;
        return ans;
    }

    
    
    // -----------------------------
    // Aqeel's Part
    // Backtracking TSP
    // -----------------------------
    public static String backtrackingMCOP(int[][] dist) 
    {
        if (!validateMatrix(dist)) 
        {
            return "Backtracking Route: Invalid cost matrix";
        }

        int n = dist.length;
        boolean[] visited = new boolean[n];
        visited[0] = true;

        bestBacktrackingCost = Integer.MAX_VALUE;
        bestBacktrackingPath = "";

        StringBuilder path = new StringBuilder(locations[0]);

        mcopBacktracking(0, dist, visited, n, 1, 0, path);

        return "Backtracking Route: " + bestBacktrackingPath + " | Total Cost: " + bestBacktrackingCost;
    }

    private static int mcopBacktracking(int pos, int[][] dist, boolean[] visited,
                                        int n, int count, int cost, StringBuilder path) 
    {
        if (count == n) 
        {
            int finalCost = cost + dist[pos][0];
            String finalPath = path.toString() + " -> " + locations[0];

            if (finalCost < bestBacktrackingCost) {
                bestBacktrackingCost = finalCost;
                bestBacktrackingPath = finalPath;
            }
            return finalCost;
        }

        int localMin = Integer.MAX_VALUE;

        for (int city = 1; city < n; city++) 
        {
            if (!visited[city]) {
                visited[city] = true;
                int originalLength = path.length();
                path.append(" -> ").append(locations[city]);

                int result = mcopBacktracking(city, dist, visited, n, count + 1,
                                              cost + dist[pos][city], path);
                localMin = Math.min(localMin, result);

                path.setLength(originalLength);
                visited[city] = false;
            }
        }

        return localMin;
    }

    
    
    // -----------------------------
    // Aqeel's Part
    // Divide and Conquer TSP
    // -----------------------------
    public static String divideAndConquerMCOP(int[][] dist) 
    {
        if (!validateMatrix(dist)) 
        {
            return "Divide & Conquer Route: Invalid cost matrix";
        }

        int n = dist.length;
        boolean[] visited = new boolean[n];
        visited[0] = true;

        bestDivideCost = Integer.MAX_VALUE;
        bestDividePath = "";

        StringBuilder path = new StringBuilder(locations[0]);

        divideAndConquerHelper(0, visited, 0, dist, n, path);

        return "Divide & Conquer Route: " + bestDividePath + " | Total Cost: " + bestDivideCost;
    }

    private static int divideAndConquerHelper(int pos, boolean[] visited, int currentCost,
                                              int[][] dist, int n, StringBuilder path) {
        if (allVisited(visited)) 
        {
            int totalCost = currentCost + dist[pos][0];
            String finalPath = path.toString() + " -> " + locations[0];

            if (totalCost < bestDivideCost) 
            {
                bestDivideCost = totalCost;
                bestDividePath = finalPath;
            }

            return totalCost;
        }

        int min = Integer.MAX_VALUE;

        for (int city = 1; city < n; city++) {
            if (!visited[city]) {
                visited[city] = true;
                int originalLength = path.length();
                path.append(" -> ").append(locations[city]);

                int cost = divideAndConquerHelper(city, visited,
                                                  currentCost + dist[pos][city],
                                                  dist, n, path);

                min = Math.min(min, cost);

                path.setLength(originalLength);
                visited[city] = false;
            }
        }

        return min;
    }

    private static boolean allVisited(boolean[] visited) 
    {
        for (boolean v : visited) 
        {
            if (!v) {
                return false;
            }
        }
        return true;
    }

    
    
    // -----------------------------
    // Faiz's Part
    // Insertion Sort
    // -----------------------------
    public static String insertionSort(int[] arr) 
    {
        if (arr == null || arr.length == 0) 
        {
            return "Sorted Array: []";
        }

        for (int i = 1; i < arr.length; i++) 
        {
            int key = arr[i];
            int j = i - 1;

            while (j >= 0 && arr[j] > key) 
            {
                arr[j + 1] = arr[j];
                j--;
            }

            arr[j + 1] = key;
        }

        return "Sorted Array: " + Arrays.toString(arr);
    }

    
    
    // -----------------------------
    // Faiz's Part
    // Binary Search
    // -----------------------------
    public static String binarySearch(int[] arr, int target) 
    {
        if (arr == null || arr.length == 0) {
            return "-1";
        }

        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int mid = (low + high) / 2;

            if (arr[mid] == target) {
                return String.valueOf(mid);
            } else if (arr[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return "-1";
    }

    
    // -----------------------------
    // Min-Heap
    // Hanan's Part
    // -----------------------------
    static class MinHeap 
    {
        private PriorityQueue<Integer> heap;

        public MinHeap() 
        {
            heap = new PriorityQueue<Integer>();
        }

        public void insert(int value) 
        {
            heap.offer(value);
        }

        public int extractMin() 
        {
            if (heap.isEmpty()) 
            {
                throw new NoSuchElementException("Heap is empty");
            }
            return heap.poll();
        }

        public int getMin() 
        {
            if (heap.isEmpty()) 
            {
                throw new NoSuchElementException("Heap is empty");
            }
            return heap.peek();
        }

        public boolean isEmpty() 
        {
            return heap.isEmpty();
        }

        public String toString() 
        {
            return heap.toString();
        }
    }

    
    
    // -----------------------------
    // Ain's Part
    // Splay Tree
    // -----------------------------
    static class SplayTree 
    {

        class Node 
        {
            int key;
            Node left;
            Node right;

            Node(int key) {
                this.key = key;
            }
        }

        private Node root;

        private Node rightRotate(Node x) 
        {
            Node y = x.left;
            x.left = y.right;
            y.right = x;
            return y;
        }

        private Node leftRotate(Node x) 
        {
            Node y = x.right;
            x.right = y.left;
            y.left = x;
            return y;
        }

        private Node splay(Node root, int key) 
        {
            if (root == null || root.key == key) 
            {
                return root;
            }

            // Key is in left subtree
            if (key < root.key) 
            {
                if (root.left == null) 
                {
                    return root;
                }

                // Zig-Zig
                if (key < root.left.key) 
                {
                    root.left.left = splay(root.left.left, key);
                    root = rightRotate(root);
                }
                // Zig-Zag
                else if (key > root.left.key) 
                {
                    root.left.right = splay(root.left.right, key);

                    if (root.left.right != null) 
                    {
                        root.left = leftRotate(root.left);
                    }
                }

                return (root.left == null) ? root : rightRotate(root);
            }

            // Key is in right subtree
            else {
                if (root.right == null) 
                {
                    return root;
                }

                // Zag-Zig
                if (key < root.right.key) 
                {
                    root.right.left = splay(root.right.left, key);

                    if (root.right.left != null) 
                    {
                        root.right = rightRotate(root.right);
                    }
                }
                // Zag-Zag
                else if (key > root.right.key) 
                {
                    root.right.right = splay(root.right.right, key);
                    root = leftRotate(root);
                }

                return (root.right == null) ? root : leftRotate(root);
            }
        }

        public void insert(int key) 
        {
            if (root == null) 
            {
                root = new Node(key);
                return;
            }

            root = splay(root, key);

            if (root.key == key) 
            {
                return;
            }

            Node newNode = new Node(key);

            if (key < root.key) 
            {
                newNode.right = root;
                newNode.left = root.left;
                root.left = null;
            } else {
                newNode.left = root;
                newNode.right = root.right;
                root.right = null;
            }

            root = newNode;
        }

        public boolean search(int key) 
        {
            root = splay(root, key);
            return root != null && root.key == key;
        }

        public String inOrder() 
        {
            StringBuilder sb = new StringBuilder();
            inOrderHelper(root, sb);
            return sb.toString().trim();
        }

        private void inOrderHelper(Node node, StringBuilder sb) 
        {
            if (node != null) 
            {
                inOrderHelper(node.left, sb);
                sb.append(node.key).append(" ");
                inOrderHelper(node.right, sb);
            }
        }
    }

    
    
    // -----------------------------
    // Driver method
    // -----------------------------
    public static void main(String[] args) 
    {
        System.out.println(greedyMCOP(costMatrix));
        System.out.println(dynamicProgrammingMCOP(costMatrix));
        System.out.println(backtrackingMCOP(costMatrix));
        System.out.println(divideAndConquerMCOP(costMatrix));

        int[] arr = {8, 3, 5, 1, 9, 2};
        System.out.println(insertionSort(arr));
        System.out.println("Binary Search (5 found at index): " + binarySearch(arr, 5));

        MinHeap heap = new MinHeap();
        heap.insert(10);
        heap.insert(3);
        heap.insert(15);
        System.out.println("Min-Heap Extract Min: " + heap.extractMin());

        SplayTree tree = new SplayTree();
        tree.insert(20);
        tree.insert(10);
        tree.insert(30);
        System.out.println("Splay Tree Search (10 found): " + tree.search(10));
    }
}






