# Spoiler free voting method

## Goal
- Given many individuals with preferences between candidates, each expressed as an ordered ranking
- Return a single ordered ranking of candidates that reflects the combined preferences of the voters
- A voter expressing their true preference should not have to worry about their vote working against them
- Many voting systems, such as first past the post or instant runoff voting, incentivize voting tactically for the lessor of two evils rather than expressing true preference. 

## Mechanics
- Instead of checking which candidate got the most votes, as in first past the post voting
- Instead of checking which candidate got the least number of votes, as in instant runoff voting
- Each candidate is compared individually to each other candidate
- If one candidate wins in comparison to every other candidate, that candidate will win (this is known as the Condorcet Criterion)

## Cycles
- If we end up with a cycle, for example, a beats b, b beats c, and c beats a
- we also consider indirect paths to victory and take the strongest path among them
- for example, if a beats c by 20 votes, yet a beats b by 30 votes, and b beats c by 40 votes, then the indirect path from a to c is a to b to c by 30 votes, as each path is only as strong as its weakest link
- if we only consider the strongest path between each pair of candidates, there can be no cycles, and we can arrange the candidates in the corresponding order
- (this is known as the Schulze Method)

## Examples

### Why pairwise methods are superior to first past the post
Let's say you have 3 candidates, let's call them "minor-improvements", "status-quo", and "radical-changes".

```
30% of the population prefers minor-improvements, then status-quo, then radical-changes
30% of the population prefers status-quo, then minor-improvements, then radical-changes
40% of the population prefers radical-changes, then minor-improvements, then status-quo
```

If you are only counting who has the most first place votes, radical-changes would win, even though this does not accurately reflect voter preference.
To see why consider this:

    70% of the voters would rather have minor-improvements than status-quo
    60% of the voters would rather have minor-improvements than radical-changes
    60% of the voters would rather have status-quo than radical-changes

When the candidates are compared in pairs, it is obvious the accurate voter preference is minor-improvements, then status-quo, then radical-changes.
But when only the voter's top most candidate is considered, we have thrown away so much information that the least preferred candidate, radical-changes, actually wins.
In a pairwise method, the candidates in this same situation would be ranked minor-improvements, then status-quo, then radical-changes, which is consistent with the actual voter preference.


### How pairwise methods reduce tactical voting
Consider this dilemma

    3 voters prefer minor-improvements, then status-quo, then radical-changes
    4 voters prefer status-quo, then minor-improvements, then radical-changes
    2 voters prefer radical-changes, then minor-improvements, then status-quo

If we are counting the most first place votes or doing instant runoff voting, although the 2 voters prefer radical-changes, they don't dare vote that way because that would throw the election to status-quo rather than minor-improvements.
It is in the best interest of the 2 voters to not express their preference accurately.
This unfairly misrepresents the number of voters who actually preferred radical-changes, as that information about their preference was lost.
A pairwise method would compare the candidates in pairs, like so:

    minor-improvements defeats status-quo 5 to 4
    minor-improvements defeats radical-changes 7 to 2
    status-quo defeats radical-changes 7 to 2

So the ranking becomes minor-improvements, then status-quo, then radical-changes.
In a pairwise method, the 2 voters could accurately express their vote, without sabotaging their own interests by causing status-quo to defeat minor-improvements.

### Why pairwise methods are superior to instant runoff voting
Instant runoff voting works like this:

> Ballots are initially counted for each elector's top choice, losing candidates are eliminated, and ballots for losing candidates are redistributed until one candidate is the top remaining choice of a majority of the voters.

The problem here is that since only the top choices are counted each round, candidates closer to the consensus preference can be the first ones eliminated.
To illustrate this, consider a contrived case with 4 candidates.
While each voter has their top choice, each voter would rather have "satisfactory" instead another voter's top choice

    4 voters prefer niche, then satisfactory, then bought, then cult
    3 voters prefer bought, then satisfactory, then niche, then cult
    3 voters prefer cult, then satisfactory, then niche, then bought

In both instant runoff and first past the post, the candidate "niche" wins, even though 60% of the voters prefer "satisfactory" to "niche".
This is because "satisfactory", the one every single voter preferred over someone else's top candidate, was the first one eliminated.

### How circular ambiguities are resolved using the “schulze method”

Let's say you have 3 candidates, call them "rock", "paper", and "scissors".
Initially there are 9 votes, like so

    3 voters rank candidates in this order: rock, scissors, paper
    3 voters rank candidates in this order: paper, rock, scissors
    3 voters rank candidates in this order: scissors, paper, rock

This results in a 3 way tie.
Now what would you expect to happen if a 10th voter voted as follows?

    1 voter ranks candidates in this order: rock, scissors, paper

The obvious answer is that now we have enough information to break the tie, ending up with an outcome the same as the last ballot cast.
How this result can be computed is a little less obvious, consider this

    rock defeats scissors 7 to 3
    paper beats rock 6 to 4
    scissors defeats paper 7 to 3

We appear to be going in a circle, indicating all candidates are still tied.
This is why we need the schulze method to detect that the tie has actually been broken.
The algorithm is a bit complex, but here is how it works conceptually.

We figure out the "strongest path" for each pair of candidates.
The direct paths have the following strengths

    rock    -(7)-scissors = 7
    scissors-(3)-rock     = 3
    paper   -(6)-rock     = 6
    rock    -(4)-paper    = 4
    scissors-(7)-paper    = 7
    paper   -(3)-scissors = 3

However, if we consider the indirect paths, we get

    rock    -(4)-paper   -(3)-scissors = 3
    scissors-(7)-paper   -(6)-rock     = 6
    paper   -(3)-scissors-(3)-rock     = 3
    rock    -(7)-scissors-(7)-paper    = 7
    scissors-(3)-rock    -(4)-paper    = 3
    paper   -(6)-rock    -(7)-scissors = 6

The result number on the right is the minimum of the two numbers on the left, you are only as strong as your weakest link.
Now that we have two possible paths to each pairing, we take the strongest ones

    rock    -(7)-scissors              = 7
    scissors-(7)-paper   -(6)-rock     = 6
    paper   -(6)-rock                  = 6
    rock    -(7)-scissors-(7)-paper    = 7
    scissors-(7)-paper                 = 7
    paper   -(6)-rock    -(7)-scissors = 6

This results in the following

    rock defeats scissors 7 to 6
    rock beats paper 7 to 6
    scissors defeats paper 7 to 6

This finally gives us exactly the result we intuitively expected

    1st rock
    2nd scissors
    3rd paper

### Verifying results against example on wikipedia

The "Load Sample" button loads the same numbers used on the [wikipedia](https://en.wikipedia.org/wiki/Schulze_method) page for the schulze method.
It illustrates a much more complicated cycle than the rock-paper-scissors example above.

## Voting Criteria
- But what about `<insert voting criteria here>`?  Doesn't that make this voting system invalid?
- This is a practical solution to the very real problem of people feeling they cannot express their true preference because the mechanics of the voting system will work against them if they do.  There are infinitely many criteria one can imagine such that it is logically impossible for any voting method to meet all of them, but ask yourself what problem you are trying to solve.  Can you think of a specific example where expressing your preferences honestly causes the outcome to be further away from what you want?  If not, then this voting system is working just fine.
