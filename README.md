Phuong Tran  
90107688

# Section I: How to Compile
For Section 2 (Building Hash-Based Join), run `java HashJoin.java`

For Section 3 (Building Block-Level Nested-Loop Join), run `java NestedLoopJoin.java`

For Section 4 (Hash-Based Aggregation), run `java HashBasedAggregation.java`, then input one of these four commands:
- SELECT Col2, SUM(RandomV) FROM A GROUP BY Col2
- SELECT Col2, SUM(RandomV) FROM B GROUP BY Col2
- SELECT Col2, AVG(RandomV) FROM A GROUP BY Col2
- SELECT Col2, AVG(RandomV) FROM B GROUP BY Col2
For this section, you can only run one command at a time.

I am using Java version 27.

# Section II: Working Parts
All are working

# Section III: Design Decisions
For Section 2 (Building Hash-Based Join), I decided to leave the records in each bucket unsorted, which meant I had to loop through each bucket to find matching A's and B's matching RandomV.

I also added a command to print out which SELECT statement was ran as well. There is no user input involved in this.

Section 4 is different, because there is user input. The user runs 'java HashBasedAggregation.java' then pastes in one of the 4 commands above. That command will run , then the program will end. So to run another command, the user must run 'java HashBasedAggregation.java' again with the new command.
