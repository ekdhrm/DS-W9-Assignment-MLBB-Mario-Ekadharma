package tree;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TreeMLBBTutorial {

    // ================================================================
    // Part A — ItemNode Class
    //
    // Each node represents one defense item in a possible build path.
    // 'children' is a List because one item can branch into MULTIPLE
    // next choices — that is exactly what makes this a tree, not a list.
    // ================================================================
    static class ItemNode {
        String name;
        String note;
        List<ItemNode> children;

        ItemNode(String name, String note) {
            this.name = name;
            this.note = note;
            this.children = new ArrayList<>();
        }

        void addChild(ItemNode child) {
            children.add(child);
        }
    }

    // ================================================================
    // Part B — Print Tree Structure
    //
    // Uses recursion: print self, then let each child print itself.
    // 'level' controls how far right we indent each node,
    // making the hierarchy visible at a glance.
    // ================================================================
    static void printTree(ItemNode node, int level) {
        if (node == null)
            return;

        String indent = "  ".repeat(level);
        System.out.println(indent + "- " + node.name + " -> " + node.note);

        for (ItemNode child : node.children) {
            printTree(child, level + 1);
        }
    }

    // ================================================================
    // Part C — Print All Root-to-Leaf Paths
    //
    // Backtracking pattern:
    // 1. Add current node to path.
    // 2. If leaf -> print the path.
    // 3. If not -> recurse into every child.
    // 4. Remove current node before returning (backtrack).
    //
    // Step 4 is critical: without it, old node names bleed into
    // sibling paths and the output becomes wrong.
    // ================================================================
    static void printAllBuildPaths(ItemNode node, List<String> path) {
        if (node == null)
            return;

        path.add(node.name);

        if (node.children.isEmpty()) {
            System.out.println(String.join(" -> ", path));
        } else {
            for (ItemNode child : node.children) {
                printAllBuildPaths(child, path);
            }
        }

        path.remove(path.size() - 1); // backtrack
    }

    // ================================================================
    // Part D — Tree Operations
    //
    // All three methods follow the same recursive skeleton:
    // base case -> handle null or leaf
    // recursive -> combine results from all children
    // This is the DRY principle applied to tree traversal.
    // ================================================================

    // Counts every node in the tree.
    static int countNodes(ItemNode node) {
        if (node == null)
            return 0;
        int total = 1; // count self
        for (ItemNode child : node.children) {
            total += countNodes(child);
        }
        return total;
    }

    // Counts only leaf nodes (nodes with no children).
    // Each leaf = one complete build path ending.
    static int countLeaves(ItemNode node) {
        if (node == null)
            return 0;
        if (node.children.isEmpty())
            return 1;
        int total = 0;
        for (ItemNode child : node.children) {
            total += countLeaves(child);
        }
        return total;
    }

    // Returns the depth of the longest root-to-leaf path.
    static int height(ItemNode node) {
        if (node == null)
            return 0;
        if (node.children.isEmpty())
            return 1;
        int maxChildHeight = 0;
        for (ItemNode child : node.children) {
            maxChildHeight = Math.max(maxChildHeight, height(child));
        }
        return 1 + maxChildHeight;
    }

    // ================================================================
    // Part E — Find Path to a Target Item
    //
    // Same backtracking idea as printAllBuildPaths, but we stop
    // as soon as we find the target and return true up the call stack.
    // If a whole subtree has no match, we backtrack (remove self)
    // and return false so the caller tries the next sibling.
    // ================================================================
    static boolean findPath(ItemNode node, String target, List<String> path) {
        if (node == null)
            return false;

        path.add(node.name);

        if (node.name.equalsIgnoreCase(target))
            return true;

        for (ItemNode child : node.children) {
            if (findPath(child, target, path))
                return true;
        }

        path.remove(path.size() - 1); // backtrack: this subtree had no match
        return false;
    }

    // ================================================================
    // Take Home Task 2 — Count How Many Times an Item Appears
    //
    // Unlike findPath, this does NOT stop early.
    // It visits every node and accumulates a running count.
    // Useful because Immortality (a final-slot item) appears
    // in multiple branches of the tree simultaneously.
    // ================================================================
    static int countItemOccurrences(ItemNode node, String target) {
        if (node == null)
            return 0;
        int count = node.name.equalsIgnoreCase(target) ? 1 : 0;
        for (ItemNode child : node.children) {
            count += countItemOccurrences(child, target);
        }
        return count;
    }

    // ================================================================
    // Take Home Task 3 — Print Only Paths Ending With a Specific Item
    //
    // Reuses the same backtracking skeleton as printAllBuildPaths.
    // The only difference: at a leaf, we check the name before printing.
    // This shows DRY thinking — same structure, one extra condition.
    // ================================================================
    static void printPathsEndingWith(ItemNode node, List<String> path, String target) {
        if (node == null)
            return;

        path.add(node.name);

        if (node.children.isEmpty()) {
            if (node.name.equalsIgnoreCase(target)) {
                System.out.println(String.join(" -> ", path));
            }
        } else {
            for (ItemNode child : node.children) {
                printPathsEndingWith(child, path, target);
            }
        }

        path.remove(path.size() - 1); // backtrack
    }

    // ================================================================
    // Main — Build the Tree and Run Everything
    // ================================================================
    public static void main(String[] args) {

        // ────────────────────────────────────────────────────────────
        // Part F — Build the Defense Item Tree
        //
        // Tree design:
        // Branch 1 (Anti-Physical): Dominance Ice path
        // Branch 2 (Anti-Magic) : Athena's Shield path
        // Branch 3 (Sustain) : Guardian Helmet path <- Task 1
        //
        // Height before Task 5 = 4
        // Immortality appears 3 times across branches <- Task 2
        // Paths ending with Immortality = 3 <- Task 3
        // ────────────────────────────────────────────────────────────

        // Root
        ItemNode root = new ItemNode(
                "Start Build",
                "Choose your defensive path based on enemy composition");

        // ── Branch 1: Anti-Physical ──────────────────────────────────
        ItemNode dominanceIce = new ItemNode(
                "Dominance Ice",
                "Reduces enemy attack speed and crit chance — core pick vs marksmen");
        ItemNode bladeArmor = new ItemNode(
                "Blade Armor",
                "Reflects a portion of physical damage back to the attacker");
        ItemNode antiqueCuirass = new ItemNode(
                "Antique Cuirass",
                "Stacking-reduces enemy physical attack — great vs fighters and assassins");
        ItemNode thunderBelt = new ItemNode(
                "Thunder Belt",
                "Adds HP and slows attackers via skill proc — good on high-skill-spam tanks");
        ItemNode immortality_A = new ItemNode(
                "Immortality",
                "Rush safety net in dominant early game — guarantees a second life");
        ItemNode bruteForce = new ItemNode(
                "Brute Force Breastplate",
                "Stacks movement speed and defense on each skill cast — high mobility tank");
        ItemNode guardianHelmetB1 = new ItemNode(
                "Guardian Helmet",
                "Massive passive HP regen — outlast sustained physical damage");

        // ── Branch 2: Anti-Magic ─────────────────────────────────────
        ItemNode athenaShield = new ItemNode(
                "Athena's Shield",
                "Magic shield scaled with max HP — core pick vs burst mages");
        ItemNode oracle = new ItemNode(
                "Oracle",
                "Amplifies all shield and HP regen effects — pairs with any sustain item");
        ItemNode radiantArmor = new ItemNode(
                "Radiant Armor",
                "Stacking magic defense — ideal vs sustained magic damage like Pharsa or Lunox");
        ItemNode cursedHelmet = new ItemNode(
                "Cursed Helmet",
                "Burns nearby enemies with magic damage per second — great for crowd control tanks");
        ItemNode immortality_B = new ItemNode(
                "Immortality",
                "Rush safety net when enemy burst is overwhelming — prioritize survival");
        ItemNode twilightArmor = new ItemNode(
                "Twilight Armor",
                "Caps burst skill damage taken — counters combo assassins like Fanny or Gusion");

        // ── Branch 3: Sustain / Initiator (Task 1) ───────────────────
        ItemNode guardianHelmetB3 = new ItemNode(
                "Guardian Helmet",
                "Sustain-first path for front-line initiators who need HP to engage repeatedly");
        ItemNode immortality_C = new ItemNode(
                "Immortality",
                "Final safety item — ensures the initiator survives diving into the enemy team");

        // ── Wire Up: Branch 1 ────────────────────────────────────────
        bladeArmor.addChild(antiqueCuirass); // heavy physical threat -> stack armor
        bladeArmor.addChild(thunderBelt); // high-spam enemy -> go slow + HP
        bruteForce.addChild(guardianHelmetB1); // mobile tank -> close with regen
        dominanceIce.addChild(bladeArmor); // serious physical threat -> add more armor
        dominanceIce.addChild(immortality_A); // dominant early game -> rush safety
        dominanceIce.addChild(bruteForce); // mobile tank style -> stack bruteforce

        // ── Wire Up: Branch 2 ────────────────────────────────────────
        oracle.addChild(radiantArmor); // sustained magic -> stacking defense
        oracle.addChild(cursedHelmet); // close-range fight -> burn nearby mages
        athenaShield.addChild(oracle); // need more sustain -> amplify regen
        athenaShield.addChild(immortality_B); // extreme burst threat -> rush safety
        athenaShield.addChild(twilightArmor); // combo assassins -> cap burst damage

        // ── Wire Up: Branch 3 ────────────────────────────────────────
        guardianHelmetB3.addChild(immortality_C);

        // ── Connect All Branches to Root ─────────────────────────────
        root.addChild(dominanceIce); // Branch 1: Anti-Physical
        root.addChild(athenaShield); // Branch 2: Anti-Magic
        root.addChild(guardianHelmetB3); // Branch 3: Sustain (Task 1)

        // ────────────────────────────────────────────────────────────
        // Part B — Print the Tree
        // ────────────────────────────────────────────────────────────
        System.out.println("===========================================");
        System.out.println("|         TREE STRUCTURE                   |");
        System.out.println("===========================================");
        printTree(root, 0);

        // ────────────────────────────────────────────────────────────
        // Part C — All Complete Build Paths
        // ────────────────────────────────────────────────────────────
        System.out.println("\n===========================================");
        System.out.println("|         ALL COMPLETE BUILD PATHS         |");
        System.out.println("===========================================");
        printAllBuildPaths(root, new ArrayList<>());

        // ────────────────────────────────────────────────────────────
        // Part D — Tree Statistics
        // ────────────────────────────────────────────────────────────
        System.out.println("\n===========================================");
        System.out.println("|         TREE STATISTICS                  |");
        System.out.println("===========================================");
        System.out.println("Total nodes  : " + countNodes(root));
        System.out.println("Leaf nodes   : " + countLeaves(root));
        System.out.println("Tree height  : " + height(root));

        // ────────────────────────────────────────────────────────────
        // Task 2 — Count How Many Times "Immortality" Appears
        //
        // Expected: 3
        // (immortality_A under DomIce, immortality_B under Athena,
        // immortality_C under CourageBulwark)
        // ────────────────────────────────────────────────────────────
        System.out.println("\n===========================================");
        System.out.println("|    TASK 2: COUNT ITEM OCCURRENCES        |");
        System.out.println("===========================================");
        String itemToCount = "Dominance Ice"; // change this to count other items
        int occurrences = countItemOccurrences(root, itemToCount);
        System.out.println("\"" + itemToCount + "\" appears " + occurrences + " time(s) in the tree.");

        // ────────────────────────────────────────────────────────────
        // Task 3 — Print Only Paths That End with Immortality
        //
        // Expected: 3 paths (via DomIce, via Athena, via GuardianHelmet)
        // ────────────────────────────────────────────────────────────
        System.out.println("\n===========================================");
        System.out.println("|    TASK 3: PATHS ENDING WITH IMMORTALITY |");
        System.out.println("===========================================");
        printPathsEndingWith(root, new ArrayList<>(), "Immortality");

        // ────────────────────────────────────────────────────────────
        // Part E + Task 4 — Search for an Item (Scanner Input)
        //
        // Original lab searched for "Corrosion Scythe" (physical item).
        // Substituted with user-typed defense item name.
        // Try typing: Radiant Armor, Cursed Helmet, Antique Cuirass, etc.
        // ────────────────────────────────────────────────────────────
        System.out.println("\n===========================================");
        System.out.println("|    PART E + TASK 4: ITEM PATH SEARCH     |");
        System.out.println("===========================================");
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter a defense item name to find its build path: ");
        String searchTarget = sc.nextLine().trim();

        List<String> foundPath = new ArrayList<>();
        if (findPath(root, searchTarget, foundPath)) {
            System.out.println("Path to \"" + searchTarget + "\":");
            System.out.println("  " + String.join(" -> ", foundPath));
        } else {
            System.out.println("\"" + searchTarget + "\" was not found in the tree.");
        }
        sc.close();

        // ────────────────────────────────────────────────────────────
        // Task 5 — Add One More Level and Observe Height Change
        //
        // Before:
        // Antique Cuirass and Radiant Armor are leaves at depth 4.
        // Tree height = 4.
        //
        // After:
        // Add Immortality as a child of each.
        // Those paths now reach depth 5.
        // Tree height = 5. <- observable change
        // ────────────────────────────────────────────────────────────
        System.out.println("\n===========================================");
        System.out.println("|    TASK 5: HEIGHT OBSERVATION            |");
        System.out.println("===========================================");

        System.out.println("Height BEFORE adding extra level : " + height(root));

        ItemNode immortality_D = new ItemNode(
                "Immortality",
                "Final defensive anchor after stacking physical resistance");
        ItemNode immortality_E = new ItemNode(
                "Immortality",
                "Final defensive anchor after stacking magic resistance");

        antiqueCuirass.addChild(immortality_D); // depth 4 -> now has a depth-5 child
        radiantArmor.addChild(immortality_E); // depth 4 -> now has a depth-5 child

        System.out.println("Height AFTER  adding extra level : " + height(root));
        System.out.println("(Added Immortality under Antique Cuirass and Radiant Armor)");

        System.out.println("\nUpdated build paths showing the new depth:");
        printAllBuildPaths(root, new ArrayList<>());
    }
}