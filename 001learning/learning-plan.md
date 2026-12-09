# ODM and Eclipse learning plan

Started: 2026-12-09  
Repository: `my-odm-lib`  
Learning application: **Sample Review**

## Goal and approach

Build a small decision service from scratch while learning Eclipse, Java models, IBM ODM rules, and Git. Follow the broad structure of NERDS_ODM with a Java XOM project, an ODM rule project, and later a test helper. This is a teaching application with fictional thresholds, not a clinical decision system.

Work through one small milestone at a time. For each milestone, explain the purpose, perform the steps in Eclipse, inspect the result, test the behavior, and commit the change. Keep notes about surprises and errors so that the repository records both the application and the learning process.

## The application we will build

A sample has an identifier, a QC result, measurements, and a review result. The first version evaluates one sample using these rules in order:

| Condition | Result |
| --- | --- |
| QC fails | `HOLD` |
| QC passes, but there are not exactly two measurements | `REPEAT` |
| QC passes, there are exactly two measurements, and their average is below 10 | `LOW` |
| QC passes, there are exactly two measurements, and their average is at least 10 | `HIGH` |

QC and measurement-count checks must prevent later classification from overwriting `HOLD` or `REPEAT`. We will define behavior for missing or invalid inputs before expanding the model. Later, a plate will contain multiple samples and the decision service will evaluate the batch.

## Repository structure

```text
my-odm-lib/
├── .gitignore
├── .project                   # Eclipse general project for the repository root
├── 001learning/
│   └── learning-plan.md
├── sampleReviewXOM/           # Java data model and calculation helpers
│   └── src/
├── sampleReviewRules/         # Planned ODM main rule project
│   ├── bom/
│   ├── rules/
│   └── deployment/
└── sampleReviewTests/         # Optional later test/helper project
```

The rule-project folders will be created by ODM tooling as needed. The tests project is a later possibility, not a requirement for starting.

A Git repository tracks all these projects together. An Eclipse workspace records which projects are open and their locations. Importing a project registers its existing files with Eclipse. It does not copy them or push them to GitHub. Project Explorer's hierarchical presentation can display nested projects beneath the repository root.

## Starting checkpoint

- [x] Create and clone the `my-odm-lib` GitHub repository.
- [x] Create `sampleReviewXOM` inside the repository using JavaSE-21.
- [x] Add a repository-level `.gitignore` for generated output and workspace metadata.
- [x] Add the repository root as an Eclipse general project.
- [x] Practice staging and committing; a local `init project` commit was visible.
- [x] Create the `001learning` folder.
- [ ] Confirm the latest commit and files are visible on GitHub.
- [ ] Create the companion `sampleReviewRules` project.

The branch shown during setup was `master`. We can keep that name, or deliberately rename it to `main` and update GitHub's default branch. These names do not change Git's behavior.

## Milestone 1 — Learn the Eclipse layout and finish the scaffold

Learn the difference between a workspace, repository, project, perspective, and view. Practice Project Explorer, Git Repositories, Git Staging, Problems, and Console. Distinguish old NERDS project errors from errors in the learning application.

Create an ODM **Main Rule Project** named `sampleReviewRules` at `my-odm-lib/sampleReviewRules`. Add `sampleReviewXOM` as its required Java execution object model. Save BOM generation until the Java classes exist.

**Completion check:** both learning projects are registered in Eclipse, both are inside the same Git checkout, and the rule project references the XOM project.

Suggested commit: `Create Sample Review rule project and link XOM`.

## Milestone 2 — Create the Java execution object model (XOM)

Learn how to create a Java package and class, add fields and methods, generate getters and setters, and run a small Java program. Create a `Sample` class with the inputs and outputs needed by the initial decision service. Choose simple types and define initial values explicitly.

Keep threshold decisions in ODM. Java can provide data access and a calculation helper such as the average of valid measurements. Decide how missing measurements are represented and validate them before calculating an average.

**Completion check:** construct a sample, inspect its fields, and verify a two-measurement average without ODM. The XOM project has no compilation errors.

Suggested branch: `feature/sample-model`.

## Milestone 3 — Create the business object model (BOM) and vocabulary

Generate a BOM entry from the Java XOM. Learn how Java classes and properties become business terms used in rule editors. Inspect and adjust verbalizations so rules read clearly.

The XOM is the executable Java model. The BOM is the business-facing model that rule authors use. Think of the BOM as a vocabulary layer over the Java objects.

**Completion check:** the rule editor offers vocabulary for the sample's QC status, measurements, and review result.

## Milestone 4 — Run the first rule locally

Create one action rule: if the sample fails QC, set its result to `HOLD`. Introduce the sample ruleset parameter, an initial ruleflow with a rule task, and a decision operation that exposes the intended input/output contract. Configure local execution or debugging using the tools available in this ODM installation.

**Completion check:** a QC-failing sample returns `HOLD`, and the debugger shows the rule executing. Understand why a decision operation, a ruleflow, and an action rule are different artifacts.

Suggested branch: `feature/qc-rule`.

## Milestone 5 — Build the graphical ruleflow

Extend the ruleflow to validate measurement count, calculate the average, and classify the sample. Learn start/end nodes, rule tasks, action tasks, transitions, and conditional paths. Use the graphical editor and inspect task properties.

**Completion check:** QC failure ends with `HOLD`; a valid QC result with the wrong measurement count ends with `REPEAT`; only valid samples reach classification.

## Milestone 6 — Add a decision table

Implement the `LOW` and `HIGH` classification as a decision table. Learn condition columns, action columns, operators, gaps, overlaps, and boundary values. Interpret warnings before deciding whether a table needs changing.

**Completion check:** an average below 10 produces `LOW`; an average exactly 10 or above produces `HIGH`. The two classification ranges do not overlap or leave a gap for valid numeric averages.

Suggested branch: `feature/classification-table`.

## Milestone 7 — Make tests repeatable

Start with the smallest local test mechanism supported by the installed Rule Designer. Add a separate Java or Maven test helper only when it makes repeated checks easier. Learn breakpoints, rule execution traces, the Problems view, and how to separate Java build errors from rule validation errors.

Cover QC failure, zero/one/three measurements, valid low/high samples, and the threshold boundary. Test a sample evaluated twice after its inputs change so an old result cannot accidentally survive. Add missing-input cases once their behavior has been defined.

**Completion check:** every defined input case has an expected result and a repeatable way to verify it.

## Milestone 8 — Evaluate a plate of samples

Add a `Plate` model containing samples. Introduce a subflow or another suitable batch-processing pattern and explain iteration state. Compare the small flow with the existing NERDS plate/specimen flow.

**Completion check:** a plate with mixed samples gets the correct independent result for every sample, including an empty-plate case. No result or iterator state leaks between executions.

## Milestone 9 — Publish and deploy to the development environment

Explain the roles of Rule Designer, Decision Center, and Rule Execution Server. Verify the cloud runtime version, the compatible XOM Java target, and available permissions before configuring deployment. The Java version used to run Eclipse does not by itself establish what bytecode the deployment server accepts.

Use a dedicated learning decision service in the development environment. Practice synchronization with Decision Center if the account supports it, create a deployment configuration, deploy a RuleApp and any required XOM, and call the decision service endpoint. Keep credentials outside Git.

**Completion check:** a known test input sent to the deployed development service returns the same expected result as local execution.

## Git practice throughout the course

1. Begin from the chosen base branch (`master` or `main`) and pull its latest changes.
2. Create and check out a feature branch for the next milestone.
3. Make a small change and verify it.
4. Review the diff in Git Staging and stage only the intended files.
5. Commit with a message describing the change.
6. Push the feature branch to `origin`.
7. Open a GitHub pull request, review it, and merge when ready.
8. Check out the base branch in Eclipse and pull the merged result.

Branch operations apply to the entire repository, including both learning projects. Commit saves a local checkpoint. Push uploads existing commits. Commit and Push performs both operations. Push HEAD pushes from the currently checked-out position; pushing an already-uploaded commit does not duplicate it.

Keep Java source, ODM source assets, learning notes, and shared Eclipse project configuration in Git. Ignore generated classes and build output. Do not delete a cloned folder while Eclipse projects still reference files in it.

## Learning notes template

For each milestone, add a short Markdown note under `001learning` containing:

- What I wanted to build.
- New concepts and what they mean in my own words.
- Steps I performed in Eclipse.
- Input and expected/actual output for the checks I ran.
- Errors encountered, their causes, and how I resolved them.
- Commit or pull request containing the work.
- Questions to revisit.

## Reference documentation

- [IBM ODM 9.6 — Design a main rule project](https://www.ibm.com/docs/en/odm/9.6.0?topic=gsbr-task-1-designing-main-rule-project-in-decision-service)
- [IBM ODM 9.6 — Define a Java XOM](https://www.ibm.com/docs/en/odm/9.6.0?topic=project-defining-java-xom)
- [IBM ODM 9.6 — Create an action rule](https://www.ibm.com/docs/en/odm/9.6.0?topic=rules-creating-action-rule)
- [IBM ODM 9.6 — Create a ruleflow](https://www.ibm.com/docs/en/odm/9.6.0?topic=ruleflows-creating-ruleflow)
- [Eclipse — Project Explorer](https://help.eclipse.org/latest/topic/org.eclipse.platform.doc.user/reference/ref-27.htm)
- [Eclipse EGit — Git tasks](https://help.eclipse.org/latest/topic/org.eclipse.egit.doc/help/EGit/User_Guide/Tasks.html)

**Next session:** create `sampleReviewRules`, connect it to `sampleReviewXOM`, and inspect the generated project structure before writing the first Java class.
