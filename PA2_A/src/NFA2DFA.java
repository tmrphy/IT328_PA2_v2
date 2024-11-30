/*
 * NFA2DFA: Program that takes in an NFA, converts it to an equivalent DFA,
 *          minimizes the DFA, and then parses the minimized DFA to see if
 *          the provided input strings are valid or not.
 * 
 * Authors: Trevor Murphy, 
 * 
 * Part A(read NFA into global vars, parse strings) : Trevor Murphy
 * Part B(convert NFA to DFA)                       : 
 * Part C(minimize DFA from part B)                 : 
 * 
 * 
 * compilation: javac NFA2DFA.java
 *         run: java NFA2DFA X.nfa
 * 
 */

import java.util.*;
import java.io.File;
import java.io.FileNotFoundException;

public class NFA2DFA {

    // **********************************************************
    // ******************** Global Variables ********************
    // **********************************************************
    // Test Strings
    private static String [] test_InputStrings;

    // NFA Variables
    private static int nfa_StateCount;
    private static Character [] nfa_Sigma;
    private static List<List<int[]>> nfa_TransitionTable = new ArrayList<List<int[]>>();
    private static int nfa_InitialState;
    private static int [] nfa_AcceptingStates;
    
    // Original DFA Variables
    private static int dfa_StateCount;
    private static Character [] dfa_Sigma;
    private static List<int[]> dfa_TransitionTable;
    private static int dfa_InitialState;
    private static int [] dfa_AcceptingStates;

    // Minimized DFA Variables
    private static int mdfa_StateCount;
    private static Character [] mdfa_Sigma;
    private static List<int[]> mdfa_TransitionTable;
    private static int mdfa_InitialState;
    private static int [] mdfa_AcceptingStates;

    // **********************************************************
    // ************************** Main **************************
    // **********************************************************

    public static void main(String[] args) throws Exception {
        
        // Checks for appropriate program usage
        validateArgs(args);

        // Student A - Load NFA from input_file
        readNFA(args[0]);
            // output NFA values + test_strings
            // test_for_readNFA();

        // TESTING VARIABLES
        setTestDFAVar();

        // TESTING VARIABLES

        
        // Student B - convert NFA loaded by readNFA to DFA
        // convertNFAtoDFA();

        // Student C - Minimize DFA from Student B
        minimizeDFA();

        // Student A - Parse Original & Minimized DFA then Output Results
        parse_and_output_results(args);

    }

    // **********************************************************
    // ************************* Methods ************************
    // **********************************************************

    // testing methods
    private static void setTestDFAVar(){
                // DFA Variables - uses X.dfa
        dfa_StateCount = 6;
        // dfa_Sigma = new Character[4];
        dfa_Sigma = new Character[]{'a', 'b', 'c', 'd'};
        dfa_TransitionTable = new ArrayList<>();
        int [] trans0 = {1, 2, 0, 3};
        int [] trans1 = {4, 3, 4, 4};
        int [] trans2 = {1, 5, 2, 3};
        int [] trans3 = {5, 3, 2, 5};
        int [] trans4 = {4, 3, 4, 4};
        int [] trans5 = {5, 5, 2, 5};
        dfa_TransitionTable.add(trans0);
        dfa_TransitionTable.add(trans1);
        dfa_TransitionTable.add(trans2);
        dfa_TransitionTable.add(trans3);
        dfa_TransitionTable.add(trans4);
        dfa_TransitionTable.add(trans5);
        dfa_InitialState = 0;
        dfa_AcceptingStates = new int[]{0, 2, 3, 5};

//        String [] pDFA_StringEvaluations = {
//                "",
//                "aabacadbdcacbacadbacaabacdcbbcadbcadbacabacabacdacabca",
//                "bacabacacbcadbdcadbcabcadbacacbacadbdcadbacbca",
//                "caabacaabcacbacadbacacbdcdcacbcabacaabacacbacabacacbd",
//                "ccccccccccacbacddcacbcaa",
//                "aabcbcabacabdcbccadbdcabacaabcabdcddcaabdcabdcaddbacaabacacbdcacbacaabcadbcadbacadbcacbcacbcadbacadbcaabcabacabdcddcab",
//                "ccccccccccccbadbacabcacbcacbacadbcadbdcaabbdcabdcadbacacbacacbcdcadbcabdacabcabdcadabacaabdcadbacddcddcacbacabaacaabacadbcaabcabcbcadb",
//                "adbacabacaabacadbacacbcabacaabacaabacadbacac",
//                "ccadbcaabcaabacaabcadbacacadbcacbacacbcadbcaabcddcabcacbacaabacdacaabcadabcaabcdacac",
//                "cccccccccccccccccccccccccc",
//                "cbadabcdcaabacacbcacbdcdcadbcacbdcacbacadbacaabcadbcaabacdcaacbacacbacbcdacabdcdcadbcddcaabcabaca",
//                "ccccdcacbdcacbdcabdcdcdcddcacbacaabacadbcaabcacbdcabacadbdcdacacbacabacaabcadbacabdcadbcacbdcacbacadbcabcabacbcabcabcabdcb",
//                "aabddcdcaabacddcacbdccabcabcdcadbcaabcaccbcaa",
//                "ccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc",
//                "ccadcbcadbacaabacacbbacabacadbddcdacbcabcaabacacbcadbacabdcddcda",
//                "cccccccadbacacbcdacabacabacaabdacddcacbacadbacdacadbacadbdcaabcaabacabacabcaadbacaabacadabacadbdcaabaca",
//                "ccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc",
//                "ccacbcacbacadbcadbcaabdcadbcabcadbacabdcacbdbcacbacabacacb",
//                "cccbadbcacbacaabcaabdcadbcaabcabacaabacadbdcabdcacbcacbcabdcddcacbbdcdacadbacadbdcacbacadbdcaddbcacbcacbcaabacacb",
//                "aabdcabacaabacaabcacbdcabacaabacaabacadbcacbdcdcaccbacacbdcaabcacbdcaabcadbcadbacabcbcaabacbcbcaabacacbacabacaabcaabdcaabacbcadbdcacd",
//                "acbdcaabacaddbdcdacadbcaabacaabacabcadbcaabcaabcaabcacbcacbdcadbaacabcabcacbabdbcddcacbacabcabcaabcaabdcaabcaabcacbacacbacadbdca",
//                "abaacaabcadcbbcaabacadbdcaabdcaabdcdacdcadbacdacacbdcdac",
//                "ccccccaccbbcadbadcddcacbdcaccb",
//                "cabcadbdcadbbacaddbdcaabdcaabacaabacadbaccabcdcadbcacbdcabdcacbacabdcdacacbdbcacbacacdbacadbcadabacacbcadbacad",
//                "ccccbaabacadbacadbacacbacaabddcadabacaacbcaabacadbacaaabacaabcabacddcabacddcacbacaabacabacaabacacbacacbdcacbcaabacabdcbbcaabaca",
//                "acbcadbacacbdcddcaabacadbacadbdcabcadbdcabacabdcaadbdcadbcaabcaabdcadbacbcadbcadcbcabcadbcaabacabdbcabacacbcabacadbcadbdcaabcadbacacbac",
//                "cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc",
//                "cadadbcadbcaabacaabcabacaabacabdcababcacbcaabdcbcacbcabcacabacadbcac",
//                "cbacbdcabacdacacbacdacadbacadbaca",
//                "caabcacbacaacdbcacddbdcdac"
//        };

    }


    // ************************ Student A ************************

    private static void parse_and_output_results(String [] args){

        // parse test DFA - outputs X.dfa
        // parseDFA(args[0], pDFA_StateCount, pDFA_Sigma, pDFA_TransitionTable, pDFA_InitialState, pDFA_AcceptingStates);


        // **********************************************************
        // ******************* output original_DFA ******************
        System.out.println("NFA " + args[0] + " to DFA " + args[0].substring(0, args[0].length() - 4) + ".dfa");
        printDFA(dfa_StateCount, dfa_Sigma, dfa_TransitionTable, dfa_InitialState, dfa_AcceptingStates);

        // parse original DFA and output results
        parseDFA(args[0], dfa_StateCount, dfa_Sigma, dfa_TransitionTable, dfa_InitialState, dfa_AcceptingStates);

        // **********************************************************
        // ****************** output minimized_DFA ******************
        System.out.println("Minimized DFA from " + args[0].substring(0, args[0].length() - 4) + ".dfa\n");

//        System.out.println("mdfa_StateCount: " + mdfa_StateCount);
//        System.out.println("mdfa_Sigma: ");
//        for(int i = 0; i< mdfa_Sigma.length;i++){
//            System.out.print(mdfa_Sigma[i] + " ");
//        }
//        System.out.println();
//        System.out.println("mdfa_InitialState: "  + mdfa_InitialState);
//        System.out.println("mdfa_AcceptingStates: ");
//        for(int i = 0; i< mdfa_AcceptingStates.length;i++){
//            System.out.print(mdfa_AcceptingStates[i] + " ");
//        }

        printDFA(mdfa_StateCount, mdfa_Sigma, mdfa_TransitionTable, mdfa_InitialState, mdfa_AcceptingStates);

        // parse minimized DFA and output results
        parseDFA(args[0], mdfa_StateCount, mdfa_Sigma, mdfa_TransitionTable, mdfa_InitialState, mdfa_AcceptingStates);

        // print reduced states
        System.out.println("|Q| " + dfa_StateCount + " -> " + mdfa_StateCount);
    }


    // parse strings into dfa and print
    // "yes" or "no" for each string to determine
    // whether or not the NFA accepts the string
    // BEFORE MINIMIZATION
        // use "original" global vars
    // AFTER MINIMIZATION
        // use "minimized" global vars
    private static void parseDFA(String filename, int state_count, Character [] sigma, List<int[]> transition_table,
                                 int initial_state, int [] accepting_states){

        int yes_count = 0;
        int no_count = 0;
        System.out.println("Parsing results of strings attached in " + filename + ":");

        // Parse strings

        // create states/DFA
        int [] states = new int[state_count];
        for(int i = 0;i<states.length;i++){
            states[i] = i;
        }

        int var_count = 0;

        // start testing strings
        for(int i = 0; i <test_InputStrings.length;i++){

            // load string to test
            String test_string = test_InputStrings[i];

            // create positional indicator
            int current_state = initial_state;

            // traverse DFA with test_string and current_state
            for(int j = 0; j<test_string.length();j++){

                // get current transition map
                int [] transition_map = transition_table.get(current_state);

                // get direction & move to next state
                for(int k = 0; k<sigma.length;k++){
                    if(test_string.charAt(j)==sigma[k]){
                        // move to next state
                        current_state = transition_map[k];
                        break;
                    }
                }

            }

            // test if ending state is an accepting state
            boolean flag = false;
            for(int j = 0; j<accepting_states.length;j++){
                if(current_state==accepting_states[j]){
                    flag = true;
                    break;
                }
            }

            // test flag
            if(flag){
                System.out.print("Yes ");
                yes_count++;
            } else {
                System.out.print("No ");
                no_count++;
            }

            // output formatting
            var_count++;
            if(var_count==15){
                System.out.println();
                var_count=0;
            }
        }
        System.out.println("\nYes: " + yes_count + " No: " + no_count);
    }

    // ************************ Student C ************************
    // Minimize DFA
    // use "minimized" global vars
    private static void minimizeDFA(){

        //Step 1: Copy DFA Variables Minimized DFA Variables
        mdfa_Sigma = dfa_Sigma;
        mdfa_InitialState = dfa_InitialState;

        //Step 2: Seperate Accepting and Non-Accepting states
        List<List<Integer>> partitions = new ArrayList<>();
        List<Integer> acceptingStates = new ArrayList<>();
        List<Integer> nonAcceptingStates = new ArrayList<>();

        for(int i = 0; i < dfa_StateCount; i++){
            if(isAcceptingState(i, dfa_AcceptingStates)){
                acceptingStates.add(i);
            }else{
                nonAcceptingStates.add(i);
            }
        }
        partitions.add(acceptingStates);
        partitions.add(nonAcceptingStates);

        // Step 3: Refine partitions iteratively
        boolean paritionsChanged;
        do {
            paritionsChanged = false;
            List<List<Integer>> newPartitions = new ArrayList<>();

            for(List<Integer> group : partitions){
                List<List<Integer>> refinedGroups = splitGroups(group, partitions);

                if(refinedGroups.size() > 1){
                    paritionsChanged = true;
                }
                newPartitions.addAll(refinedGroups);
            }
            partitions = newPartitions;

        } while(paritionsChanged);

        //Step 4: Create new transition table and states
        mdfa_StateCount = partitions.size();
        mdfa_TransitionTable = new ArrayList<>();
        List<Integer> newAcceptingStates = new ArrayList<>();

        for(int i = 0; i < partitions.size(); i++){
            List<Integer> group = partitions.get(i);

            //Map each group to a new state
            if(containsAny(group, dfa_AcceptingStates)){
                newAcceptingStates.add(i);
            }

            //Create new transition row for this group
            int[] newTransitionRow = new int [dfa_Sigma.length];
            for(int j = 0; j < dfa_Sigma.length; j++){
                int targetState = dfa_TransitionTable.get(group.get(0))[j];
                newTransitionRow[j] = findGroupIndex(targetState, partitions);
            }
            mdfa_TransitionTable.add(newTransitionRow);
        }

        //Step 5: Update minimized DFA accepting states
        mdfa_AcceptingStates = newAcceptingStates.stream().mapToInt(Integer::intValue).toArray();

        //Step 6: Update minimized DFA initial state
        mdfa_InitialState = findGroupIndex(dfa_InitialState, partitions);
    }

    //Helper Methods for Student C:

    // Used to check if a state is accepting
    private static boolean isAcceptingState(int state, int[] acceptingStates){
        for(int accepting : acceptingStates){
            if(state == accepting){
                return true;
            }
        }
        return false;
    }

    // Split a group of states into subgroups
    private static List<List<Integer>> splitGroups(List<Integer> group, List<List<Integer>> partitions){
        List<List<Integer>> subgroups = new ArrayList<>();

        for(int state: group){
            boolean added = false;
            for(List<Integer> subgroup : subgroups){
                if(haveSameTransitions(state, subgroup.get(0), partitions)){
                    subgroup.add(state);
                    added = true;
                    break;
                }
            }
            if(!added){
                List<Integer> newGroup = new ArrayList<>();
                newGroup.add(state);
                subgroups.add(newGroup);
            }
        }
        return subgroups;
    }

    // Check if two states have the same transition
    private static boolean haveSameTransitions(int state1, int state2, List<List<Integer>> partitions){
        for(int i = 0; i < dfa_Sigma.length; i++){
            int target1 = dfa_TransitionTable.get(state1)[i];
            int target2 = dfa_TransitionTable.get(state2)[i];

            if(findGroupIndex(target1, partitions) != findGroupIndex(target2, partitions)){
                return false;
            }
        }
        return true;
    }

    // Find the index of the parition group a state belongs to
    private static int findGroupIndex(int state, List<List<Integer>> partitions){
        for(int i = 0; i < partitions.size(); i++){
            if(partitions.get(i).contains(state)){
                return i;
            }
        }
        return -1; // This should never happen
    }

    // Check if a group contains any of the specific states
    private static boolean containsAny(List<Integer> group, int[] states){
        for(int state: states){
            if(group.contains(state)){
                return true;
            }
        }
        return false;
    }

    // ************************ Student B ************************
    // convert <fn>.nfa to dfa 
        // use "original" global vars
    private static void convertNFAtoDFA() {
        dfa_TransitionTable=new ArrayList<>();
        dfa_InitialState=0;
        dfa_Sigma=nfa_Sigma;
        List<List<Integer>> dfa_States=new ArrayList<>();
        List<List<Integer>> unprocessedStates=new ArrayList<>();

        List<Integer> dfaInitial=new ArrayList<>();
        dfaInitial.add(dfa_InitialState);
        dfaInitial=lambdaClosure(dfaInitial);
        dfa_States.add(dfaInitial);
        unprocessedStates.add(dfaInitial);

        while (!unprocessedStates.isEmpty()) {
            List<Integer> currentState=unprocessedStates.remove(0);
            int[] transitions=new int[dfa_Sigma.length];

            // For each symbol
            for (int i=0; i<dfa_Sigma.length; i++) {
                char symbol=dfa_Sigma[i];
                List<Integer> moveStates=move(currentState, symbol);
                List<Integer> closureStates=lambdaClosure(moveStates);

                // Check if it already exists
                if (!dfa_States.contains(closureStates)) {
                    dfa_States.add(closureStates);
                    unprocessedStates.add(closureStates);
                }
                transitions[i]=dfa_States.indexOf(closureStates);
            }
            dfa_TransitionTable.add(transitions);
        }
        dfa_StateCount=dfa_States.size();

        // Find accepting states
        List<Integer> dfaAcceptingStates=new ArrayList<>();
        for (int i=0; i<dfa_States.size(); i++) {
            List<Integer> state=dfa_States.get(i);
            for (int acceptState:nfa_AcceptingStates) {
                if (state.contains(acceptState)) {
                    dfaAcceptingStates.add(i);
                    break;
                }
            }
        }

        dfa_AcceptingStates=dfaAcceptingStates.stream().mapToInt(Integer::intValue).toArray();
    }

    // Helper method for lambda-closure
    private static List<Integer> lambdaClosure(List<Integer> states) {
        Set<Integer> closure = new HashSet<>(states); // Use a set to avoid duplicates
        Stack<Integer> stack = new Stack<>();
        stack.addAll(states);

        while (!stack.isEmpty()) {
            int currentState = stack.pop();

            // Get epsilon (lambda) transitions for the current state
            if (currentState < nfa_TransitionTable.size()) {
                List<int[]> transitions = nfa_TransitionTable.get(currentState);
                if (!transitions.isEmpty() && transitions.size() > dfa_Sigma.length) {
                    int[] epsilonTransitions = transitions.get(dfa_Sigma.length); // Epsilon is the last entry
                    for (int nextState : epsilonTransitions) {
                        if (!closure.contains(nextState)) {
                            closure.add(nextState);
                            stack.push(nextState);
                        }
                    }
                }
            }
        }

        return new ArrayList<>(closure);
    }

    // Helper method to find the states reachable from a set of states given a symbol
    private static List<Integer> move(List<Integer> states, char symbol) {
        List<Integer> reachableStates=new ArrayList<>();
        int symbolIndex=Arrays.asList(nfa_Sigma).indexOf(symbol);

        for (int state:states) {
            if (symbolIndex>=0&&symbolIndex<nfa_TransitionTable.get(state).size()) {
                int[] transitions=nfa_TransitionTable.get(state).get(symbolIndex);
                for (int nextState:transitions) {
                    if (!reachableStates.contains(nextState)) {
                        reachableStates.add(nextState);
                    }
                }
            }
        }

        return reachableStates;
    }

    private static void printDFA(int StateCount, Character[] Sigma, List<int[]> TransitionTable, int InitialState,
                                 int[] AcceptingStates) {
        System.out.println("|Q|: "+StateCount);
        System.out.print("Sigma:");
        for (char symbol:Sigma)
            System.out.print(" "+symbol);

        System.out.println();
        System.out.println("----------------------------------------");
        for (int state=0; state<TransitionTable.size(); state++) {
            System.out.print(state+":");
            int[] transitions=TransitionTable.get(state);

            for (int i=0; i<Sigma.length; i++) {
                int targetState=transitions[i];
                if (targetState!=-1) { // Assuming -1 represents no transition
                    System.out.print(" {"+targetState+"}");
                } else {
                    System.out.print(" {}");
                }
            }
            System.out.println();
        }
        System.out.println("----------------------------------------");
        System.out.println("Initial State: "+InitialState);
        System.out.print("Accepting State(s):");
        for (int state:AcceptingStates)
            System.out.print(" "+state);

        System.out.println();
    }

    // ************************ Student A ************************
    // read <filename>.nfa into global variables
    private static void readNFA(String filename) throws FileNotFoundException {

        // parse file for nfa variables
        Scanner scan = new Scanner(new File(filename));

        // get state count
        String state_count = scan.nextLine();
        nfa_StateCount = Integer.parseInt(state_count.substring(5));

        // get sigma
        String sigma = scan.nextLine();
        sigma = sigma.substring(7);
        sigma = sigma.replace(" ", "");
        nfa_Sigma = new Character[sigma.length()];
        for(int i = 0; i<sigma.length();i++){
            nfa_Sigma[i] = Character.valueOf(sigma.charAt(i));
        }

        // load states
        scan.nextLine(); // skip line
        for(int i = 0;i<nfa_StateCount;i++){
            String state = scan.nextLine();
            List<int[]> list = new ArrayList<>();

            for(int j = 0; j<state.length();j++){

                if(state.charAt(j) == '{'){
                    StringBuilder transitions = new StringBuilder();
                    ArrayList<Integer> inner_list = new ArrayList<>();

                    for(int k = j;k<state.length();k++){
                        if(state.charAt(k)=='{'){
                            k++;
                        }

                        transitions.append(state.charAt(k));

                        if(state.charAt(k)== ','){
                            transitions.deleteCharAt(transitions.length()-1);
                            inner_list.add(Integer.parseInt(String.valueOf(transitions)));
                            transitions = new StringBuilder();
                        }

                        if(state.charAt(k)=='}'){
                            if(transitions.charAt(0)=='}'){
                                break;
                            }

                            transitions.deleteCharAt(transitions.length()-1);
                            inner_list.add(Integer.parseInt(String.valueOf(transitions)));

                            break;
                        }
                    }
                    int [] int_arr = new int[inner_list.size()];
                    for(int k = 0; k < int_arr.length; k++){
                        int_arr[k] = inner_list.get(k);
                    }
                    list.add(int_arr);
                }
            }
            nfa_TransitionTable.add(list);
        }
        scan.nextLine(); // skip line

        // get initial state
        String in_state = scan.nextLine();
        nfa_InitialState = Integer.parseInt(String.valueOf(in_state.charAt(in_state.length()-1)));

        // get accepting states
        String acc_states = scan.nextLine();
        acc_states = acc_states.substring(20);
        StringBuilder state = new StringBuilder();
        ArrayList<Integer> acc_state_list = new ArrayList<>();
        for(int i = 0; i<acc_states.length();i++){
            state.append(acc_states.charAt(i));
            if(acc_states.charAt(i)==','){
                state.deleteCharAt(state.length()-1);
                // add to acc_state_list
                acc_state_list.add(Integer.parseInt(String.valueOf(state)));
                // reset state
                state = new StringBuilder();
            }
            if(i+1 == acc_states.length()){
                // add to acc_state_list
                acc_state_list.add(Integer.parseInt(String.valueOf(state)));
                // reset state
                state = new StringBuilder();
            }
        }
        nfa_AcceptingStates = new int[acc_state_list.size()];
        for(int i = 0; i < nfa_AcceptingStates.length; i++){
            nfa_AcceptingStates[i] = acc_state_list.get(i);
        }

        // get input strings
        scan.nextLine();
        scan.nextLine();
        ArrayList<String> test_strings = new ArrayList<>();
        while(scan.hasNext()){
            String ts = scan.nextLine();
            test_strings.add(ts);
        }
        test_InputStrings = new String[test_strings.size()];
        for(int i = 0; i<test_strings.size();i++){
            test_InputStrings[i] = test_strings.get(i);
        }

        scan.close();
    }

    private static void validateArgs(String [] args){
        if(args.length != 1){
            System.err.println("Incorrect Usage.");
            System.err.println("Correct Usage: java NFA2DFA <filename>.nfa");
            System.exit(1);
        }

        String file_extension = args[0].substring(args[0].length()-4, args[0].length());

        if(!file_extension.equals(".nfa")){
            System.err.println("Incorrect filetype.");
            System.err.println("Must use .nfa filetype");
            System.exit(1);
        }

    }

    // ************************ Output for Testing ************************

    private static void test_for_readNFA(){

        // output statecount
        System.out.println(nfa_StateCount);

        // output sigma
        for(int i = 0;i<nfa_Sigma.length;i++){
            System.out.print(nfa_Sigma[i]);
        }
        System.out.println();

        // output transition table
        for(int i = 0;i<nfa_StateCount;i++){

            for( int j = 0; j<nfa_TransitionTable.get(i).size(); j++){
                System.out.print(Arrays.toString(nfa_TransitionTable.get(i).get(j)));
            }

            System.out.println();

        }

        // output initial state
        System.out.println(nfa_InitialState);

        // output accepting state
        for(int i = 0;i<nfa_AcceptingStates.length;i++){
            System.out.print(nfa_AcceptingStates[i]);
        }
        System.out.println();

        // output test input strings
        for(int i = 0;i<test_InputStrings.length;i++){
            System.out.println(test_InputStrings[i]);
        }

    }

}
