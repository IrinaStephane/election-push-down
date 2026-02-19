import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {

    private final DBConnection dbConnection = new DBConnection();

    // Q1 - Nombre total de votes
    public long countAllVotes() {
        String sql = "SELECT COUNT(*) AS total_votes FROM vote";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getLong("total_votes");

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Q2 - Nombre de votes par type
    public List<VoteTypeCount> countVotesByType() {

        String sql = """
                SELECT vote_type, COUNT(*) AS count
                FROM vote
                GROUP BY vote_type
                ORDER BY vote_type
                """;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<VoteTypeCount> result = new ArrayList<>();

            while (rs.next()) {
                result.add(
                        new VoteTypeCount(
                                VoteTypeEnum.valueOf(rs.getString("vote_type")),
                                rs.getLong("count")
                        )
                );
            }

            return result;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Q3 - Votes valides par candidat
    public List<CandidateVoteCount> countValidVotesByCandidate() {

        String sql = """
                SELECT c.name AS candidate_name,
                       COUNT(v.id) AS valid_vote
                FROM candidate c
                LEFT JOIN vote v
                  ON v.candidate_id = c.id
                 AND v.vote_type = 'VALID'
                GROUP BY c.id, c.name
                ORDER BY c.id
                """;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<CandidateVoteCount> result = new ArrayList<>();

            while (rs.next()) {
                result.add(
                        new CandidateVoteCount(
                                rs.getString("candidate_name"),
                                rs.getLong("valid_vote")
                        )
                );
            }

            return result;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Q4 - Résumé global
    public VoteSummary computeVoteSummary() {

        String sql = """
                SELECT
                  SUM(CASE WHEN vote_type='VALID' THEN 1 ELSE 0 END) AS valid_count,
                  SUM(CASE WHEN vote_type='BLANK' THEN 1 ELSE 0 END) AS blank_count,
                  SUM(CASE WHEN vote_type='NULL' THEN 1 ELSE 0 END) AS null_count
                FROM vote
                """;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();

            return new VoteSummary(
                    rs.getLong("valid_count"),
                    rs.getLong("blank_count"),
                    rs.getLong("null_count")
            );

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Q5 - Taux de participation
    public double computeTurnoutRate() {

        String sql1 = "SELECT COUNT(DISTINCT voter_id) AS voted_count FROM vote";
        String sql2 = "SELECT COUNT(*) AS total_voters FROM voter";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps1 = conn.prepareStatement(sql1);
             ResultSet rs1 = ps1.executeQuery();
             PreparedStatement ps2 = conn.prepareStatement(sql2);
             ResultSet rs2 = ps2.executeQuery()) {

            rs1.next();
            rs2.next();

            long voted = rs1.getLong("voted_count");
            long total = rs2.getLong("total_voters");

            if (total == 0) return 0.0;

            return (double) voted / total;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Q6 - Gagnant
    public ElectionResult findWinner() {

        String sql = """
                SELECT c.name AS candidate_name,
                       COUNT(v.id) AS valid_vote_count
                FROM candidate c
                LEFT JOIN vote v
                  ON v.candidate_id = c.id
                 AND v.vote_type='VALID'
                GROUP BY c.id, c.name
                ORDER BY valid_vote_count DESC, c.id
                LIMIT 1
                """;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return new ElectionResult(
                        rs.getString("candidate_name"),
                        rs.getLong("valid_vote_count")
                );
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
