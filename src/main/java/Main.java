public class Main {

    public static void main(String[] args) {

        DataRetriever dataRetriever = new DataRetriever();

        System.out.println("Q1 - Total votes:");
        System.out.println(dataRetriever.countAllVotes());

        System.out.println("\nQ2 - Votes by type:");
        dataRetriever.countVotesByType()
                .forEach(System.out::println);

        System.out.println("\nQ3 - Valid votes by candidate:");
        dataRetriever.countValidVotesByCandidate()
                .forEach(System.out::println);

        System.out.println("\nQ4 - Vote summary:");
        System.out.println(dataRetriever.computeVoteSummary());

        System.out.println("\nQ5 - Turnout rate:");
        System.out.println(dataRetriever.computeTurnoutRate());

        System.out.println("\nQ6 - Winner:");
        System.out.println(dataRetriever.findWinner());
    }
}
