# Test design techniques

Choosing *which* cases to run is the part of testing that tools cannot do for you. These lessons put
the classic black-box techniques into TestNG data providers, so each row says which partition,
boundary, rule or transition it covers. Package: `src/test/java/.../testng/testdesign`.

```bash
./mvnw test -Dsuite=suites/test-design.xml   # also part of the default offline suite
```

| Technique | Class | Code under test | Cases |
|-----------|-------|-----------------|-------|
| Equivalence partitioning | `TransferLimitTest.onePerPartition` | `TransferLimit`: 1.00 to 1,00,000.00 per transfer, 2,00,000.00 per day | one value per partition |
| Boundary value analysis | `TransferLimitTest.perTransferBoundaries`, `dailyLimitBoundaries` | the same limits | min - 1, min, min + 1, max - 1, max, max + 1; the daily total around its limit |
| Decision table | `FraudDecisionTest` | `FraudDecision`: international, high-risk merchant, over threshold, card present | all 16 rules, plus a check that the table is complete |
| State transition | `CardLifecycleTest` | `CardLifecycle`: issued, active, blocked, expired, closed | 9 valid arrows, 16 invalid cells, two sequences |
| Pairwise | `PairwiseCheckoutTest` | `Checkout`: browser x channel x payment method x currency | about 12 to 20 cases instead of 108, every pair covered |

## How each technique works

**Equivalence partitioning.** Split the inputs into groups the system should treat the same way:
below the minimum, valid, above the maximum. One value from each group is enough, because if 25,000
works, 30,000 almost certainly does too. Partitions also exist for outputs and for invalid input types
(empty, letters, negative).

**Boundary value analysis.** Defects cluster at the edges: `<` written as `<=`, an off-by-one in a
loop, a limit compared in rupees on one side and paise on the other. Test on each boundary and on
both sides of it (three-value BVA). Remember boundaries that are not on a single field, like a daily
total (`dailyLimitBoundaries`), and what happens when two rules fail at once
(`perTransferRuleWinsOverDailyRule`).

**Decision tables.** When the outcome depends on a combination of conditions, write every
combination with its expected outcome and review the table with the product owner. With n yes/no
conditions there are 2^n rules; rules whose outcome does not depend on a condition can be collapsed
(R1 to R4 here). The table finds holes in the specification before any code exists: R9 asks whether
a domestic card at a gambling merchant should really be approved.

**State transition testing.** Draw the states and the events that move between them, then turn it
into a table (states as rows, events as columns). Valid cells give the positive tests (0-switch: each
arrow once); empty cells give the negative tests, which is where defects such as "unblock an expired
card" live. Sequences of two transitions (1-switch) catch state that is not reset correctly.

**Pairwise testing.** For configuration matrices (browser, OS, channel, method, currency), the full
product explodes. Most defects come from one value or from two values together, so a set in which
every pair appears at least once finds most of them. `Pairwise` shows a greedy all-pairs generator;
in real projects use PICT or ACTS, which add constraints ("Safari only on macOS") and 3-way coverage
for risky areas.

**Others to name in an interview:** error guessing and exploratory charters (experience-based),
cause-effect graphs (a visual form of decision tables), use-case and user-journey tests, risk-based
selection (test more where failure costs more, such as money movement), and property-based tests
for rules over all inputs (see `learn-junit5` topic 28).

## Interview questions

**Beginner**
- *What is equivalence partitioning?* Dividing inputs into classes the system treats the same, then
  testing one value per class. (`TransferLimitTest.onePerPartition`)
- *What is boundary value analysis?* Testing at and around the edges of each partition, because
  off-by-one errors happen there. (`perTransferBoundaries`)
- *Two-value or three-value BVA?* Two-value tests the boundary and the nearest value outside it;
  three-value adds the nearest value inside. Three-value catches `>=` written as `==`.
- *What is a decision table?* A table of condition combinations and the expected action for each,
  used when business rules combine several inputs. (`FraudDecisionTest`)
- *How do TestNG data providers help?* Each technique produces rows; one test method runs once per
  row, and the first column names the case in the report.

**Intermediate**
- *A field accepts 1 to 100,000 rupees. Which values do you test?* 0.99, 1.00, 1.01, 99,999.99,
  100,000.00, 100,000.01, plus negative, empty, letters and too many decimals. Ask whether the limit is
  in rupees or paise and whether it is per transfer or per day.
- *How many rules does a decision table with 4 conditions have, and how do you reduce them?* 16. Merge
  rules where a condition does not change the outcome, and agree the merge with the business.
- *What do you test in a state machine?* Every valid transition, every invalid one (from the empty
  cells), final states that accept nothing, and sequences such as block, unblock, block.
- *Why pairwise and when not?* It cuts a large matrix to a fraction while covering every two-way
  interaction. Do not use it alone where three-way interactions are known risks, or for a small
  matrix you can run in full.
- *How do you show which technique covers a requirement?* Name the partition, boundary, rule or
  transition in the test data and link the test to the requirement (tags, Allure links, a traceability
  matrix).

**Advanced**
- *Card states for a payments product: what would you add beyond this lesson?* Temporary vs permanent
  block, lost/stolen with reissue, PIN-blocked after three wrong PINs, renewal before expiry, and the
  rule that authorisations, refunds and chargebacks behave differently in each state.
- *How do you combine techniques?* Partitions and boundaries per field, a decision table for how fields
  combine, a state model for the lifecycle, pairwise for the environment matrix, and risk to decide
  how deep to go in each area.
- *How do test design techniques fit automation and CI?* They decide the rows; automation runs them on
  every change. Keep the data next to the test (data providers or files) so reviewers can see the
  coverage, and keep exploratory testing for what the techniques do not model.
- *A tester wrote 300 cases for one form. How do you review them?* Map them to partitions and
  boundaries: usually many sit in the same partition and some boundaries are missing. Replace
  duplicates with the missing edges.
- *How do you test a rule engine whose rules change monthly?* Generate the decision table from the
  rule configuration, test each rule and the overlaps, and add property tests for invariants (no
  payment both approved and declined).

**Mistake:** testing only typical values ("happy path plus one error"), which leaves every boundary
and every invalid transition untested.

## Official references

- [ISTQB Foundation Level syllabus](https://www.istqb.org/certifications/certified-tester-foundation-level) (black-box techniques)
- [PICT, Microsoft's pairwise tool](https://github.com/microsoft/pict)
- [TestNG data providers](https://testng.org/#_parameters_with_dataproviders)
