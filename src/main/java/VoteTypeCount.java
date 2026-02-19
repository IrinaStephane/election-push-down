public class VoteTypeCount {

    private VoteTypeEnum voteType;
    private long count;

    public VoteTypeCount() {}

    public VoteTypeCount(VoteTypeEnum voteType, long count) {
        this.voteType = voteType;
        this.count = count;
    }

    public VoteTypeEnum getVoteType() {
        return voteType;
    }

    public void setVoteType(VoteTypeEnum voteType) {
        this.voteType = voteType;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return voteType + " = " + count;
    }
}
