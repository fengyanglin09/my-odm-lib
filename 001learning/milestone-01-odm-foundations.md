# Milestone 1 — Understand ODM and finish the project setup

[Back to the learning plan](learning-plan.md#milestone-1--learn-the-eclipse-layout-and-finish-the-scaffold)

Status: in progress. The repository and Java project exist. Complete the rule-project setup below in Eclipse, then check off the final checklist. This document does not create the projects for you.

## 1. What are we building?

Our learning application will receive a sample's QC status and measurements, evaluate business rules, and return a review result. For example, a failed QC check will produce `HOLD`.

There are three parts to understand before writing code:

### XOM

- **Full name:** Execution Object Model
- **Job in our application:** Java classes and objects containing the data the rules execute against

### BOM

- **Full name:** Business Object Model
- **Job in our application:** A business-facing model of classes, properties, and methods used to author rules

### Rules

- **Full name:** Business rules
- **Job in our application:** Conditions and actions that decide what happens to the data

The BOM has a vocabulary that gives its elements readable business phrases. The BOM is more than a list of English words: it also defines the types and members behind those words. A BOM-to-XOM mapping connects these business elements to their executable counterparts.

**Analogy:** imagine a sample review form. The XOM defines the form's actual fields and values. The BOM and its vocabulary provide the labels the reviewer understands. The rules are the review instructions. The engine applies those instructions to a particular filled-in form.

This course uses a Java XOM. ODM also supports other modeling approaches; we will focus on Java so the relationship is easy to inspect.

## How business users will use what we build

A common ODM workflow is for developers to provide the data model, vocabulary, and execution structure, while business experts define the policy using those building blocks. Business authors can create rules without writing Java, although they still need to understand the business policy, conditions, actions, and testing.

Think of this as a **rule-writing kit**. We create the available pieces and connect them to the application. Business users combine those pieces into decisions. The quality of the kit determines which policies they can express clearly.

### Step 1 — We provide the data and operations

As developers, we create the Java `Sample` class in the XOM project. It holds QC status, measurements, and a review result. Its methods let the rules read those values, calculate an average, and update the result.

We also prepare the decision operation's inputs and outputs and the flow that controls which rule groups execute. For example, our flow will ensure a QC-failing sample is held before classification can overwrite its result.

### Step 2 — We provide business concepts and readable phrases

We create the BOM and vocabulary so an author can use a concept such as “the sample passed QC” rather than needing to understand `sample.isQcPassed()`.

The BOM describes the available concepts. The vocabulary gives them readable wording. The mapping connects the business elements to the Java implementation. We choose which useful properties and actions to expose.

### Step 3 — A business user writes a rule in the browser

After we publish the decision service, an authorized business user opens **Decision Center → Library → the decision service → a branch or release/activity → Decision Artifacts**. They can create an action rule or edit a decision table.

Conceptually, the QC rule might read:

```text
if
    the sample has failed QC
then
    set the review result of the sample to "HOLD";
```

This example illustrates the meaning. The exact valid wording depends on the vocabulary we configure. Decision Center's editor guides the author toward available terms and valid rule syntax.

This is a structured business language. Arbitrary English sentences do not automatically become executable rules. The business author works with the concepts, types, and actions supplied by the model.

### Step 4 — Business users change policy within those building blocks

- **Change a threshold from 10 to 12.** This can be an edit to a rule or decision table, with no Java change when the existing model already supports the decision.
- **Add a condition using an existing property.** The author can create another rule using that exposed concept, subject to their editing permissions and the service's rule selection and flow.
- **Use a new concept such as patient age.** If the application does not supply age and the BOM does not expose it, a developer must add the required data and modeling support first.

Business users can also use a prepared decision table by entering condition values and actions in rows. Templates can provide another starting point. The amount of freedom offered depends on the application's design and the organization's workflow.

### Step 5 — The team tests, reviews, and deploys the change

The team compares actual results with expected results, reviews the policy change, and deploys an approved version. Who can author, approve, or deploy depends on the organization's permissions and process. Being able to edit a rule does not necessarily grant deployment access.

Saving a rule in Decision Center does not automatically replace the version running on the execution server. After deployment, the client application sends sample data to the execution API, ODM applies the deployed rules, and the application receives the result.

```text
Developer prepares the model, vocabulary, and execution structure
                         ↓
Business author creates or changes a rule in Decision Center
                         ↓
Team tests and reviews the change, then deploys a version
                         ↓
Application sends sample data → ODM executes → result returns
```

### You will practice both roles

First, you will act as the developer in Eclipse and build the Java model, BOM, vocabulary, and initial rules. Later, you will act as the business author in Decision Center and change a threshold through the browser. You will then test and deploy that change and observe its effect through the API.

This is why we start with XOM and BOM: we are preparing the building blocks that make meaningful business-user rule authoring possible.

References: [IBM — Decision Center overview](https://www.ibm.com/docs/en/odm/9.6.0?topic=center-overview) and [IBM — Business object model](https://www.ibm.com/docs/en/odmoc?topic=bom-introducing-business-object-model).

## 2. Follow one value through XOM, BOM, and a rule

In Milestone 2 we will create a Java class named `Sample`. It will contain a QC flag and a result, with methods such as `isQcPassed()` and `setReviewResult(...)`.

1. **Start with the sample's data (XOM).**

    The Java object holds the QC result. Calling `sample.isQcPassed()` returns `false`, meaning QC failed.

2. **Describe that data as a business property (BOM).**

    The BOM exposes a Boolean property representing whether the sample passed QC. Its mapping connects that property to the Java accessor.

3. **Give the property readable wording (vocabulary).**

    A phrase such as “the QC passed status of the sample” lets a rule author refer to that property.

4. **Check a condition in the rule.**

    The rule checks whether the sample's QC passed status is false.

5. **Apply the rule's action.**

    When that condition is met, the rule sets the sample's review result to `HOLD`.

6. **Read the result from the Java object (XOM).**

    After execution, calling `sample.getReviewResult()` returns `"HOLD"`.

The phrases here illustrate the meaning; they are not guaranteed copy-and-paste BAL syntax. In the BOM lesson, we will inspect the generated vocabulary and choose phrases supported by the editor.

A Java-style sketch of the behavior is:

```java
if (!sample.isQcPassed()) {
    sample.setReviewResult("HOLD");
}
```

We will author that business decision as an ODM rule. This sketch only helps connect the readable rule to the operations on a Java object.

The same Sample class can describe thousands of sample objects, each with different values. The BOM describes the available concepts; it is not a second database holding copies of those sample records.

## 3. How the parts work together

During development:

```text
Write and compile Sample.java in the XOM project
                       ↓
Generate selected BOM elements from the compiled Java model
                       ↓
Inspect the mapping and give the elements readable vocabulary
                       ↓
Write business rules using that vocabulary
```

When the decision executes:

```text
Input data → Sample object → executable rules → updated Sample/result
                                  ↑
                    BOM-to-XOM mapping connects
                    authored concepts to Java members
```

The rule engine uses executable rule logic and the execution model. It does not interpret arbitrary English from a user at request time. A web request will later supply sample data to a deployed decision operation.

When we generate the BOM from our Java XOM, many elements can use the default mapping. With the wizard's getter/setter-as-attributes option, Java accessors can appear as BOM properties. Explicit mappings are available for business concepts that do not directly match the Java model; that is a later topic.

Changing a rule threshold usually changes rule content. Adding a new data concept, such as a specimen category, may require a Java-model change, a BOM update, and vocabulary changes before a rule can use it. Giving an existing property a clearer phrase changes its verbalization, not the underlying sample value.

References: [IBM — BOM generated from Java XOM](https://www.ibm.com/docs/en/odm/9.6.0?topic=model-mapping-bom-created-from-java-xom) and [IBM — BOM-to-XOM mapping](https://www.ibm.com/docs/en/odm/9.6.0?topic=mapping-rule-language-extender).

## 4. Where these parts live

Our target layout is:

```text
my-odm-lib/                         Git repository and Eclipse container project
├── 001learning/                   Lessons and your notes
├── sampleReviewXOM/               Java project
│   └── src/                       Sample.java will be written in Milestone 2
└── sampleReviewRules/             ODM main rule project
    ├── bom/                       BOM and vocabulary will be added in Milestone 3
    ├── rules/                     Action rules, tables, and ruleflows later
    └── deployment/                Decision operations/configurations later
```

Some folders may appear only as their artifacts are created. The BOM lives in the rule project; we do not need a third Eclipse project named BOM.

`sampleReviewXOM` is currently an ordinary Java project selected to serve as our execution model. Naming a project XOM alone does not connect it to ODM. We must explicitly tell the rule project to use it.

The workspace is Eclipse's desk: it remembers project locations and settings. The repository is the collection of files Git versions together. A perspective arranges views and editors; changing perspective does not move your files. Project Explorer can show the repository as a hierarchy, while Rule Explorer provides an ODM-oriented view of its artifacts.

## 5. Confirm the Java project already exists

In Project Explorer, expand `my-odm-lib` and `sampleReviewXOM`.

- Confirm that `src` and a JRE System Library are present.
- Right-click `sampleReviewXOM` → **Properties → Resource** and check that its location is `/Users/lin.pengpeng/eclipse-workspace/my-odm-lib/sampleReviewXOM`.
- Keep the existing project. There is no need to recreate or move it.

An empty `src` is expected at this milestone. We are preparing the containers before adding the Sample class.

## 6. Create the ODM main rule project

1. Open **Window → Perspective → Open Perspective → Other → Rule**.
2. In **Rule Project Map** (the content may say Decision Service Map), click **Create main rule project**. If the view is hidden, use **Window → Show View → Other** to locate it.
3. If a project-type selection appears, choose **Decision Service Rule Projects → Main Rule Project**, then **Next**.
4. Set the project name to `sampleReviewRules`.
5. Uncheck **Use default location** and set the location to `/Users/lin.pengpeng/eclipse-workspace/my-odm-lib/sampleReviewRules`.
6. Finish the wizard.

If you already see a project with this name, inspect its location before creating anything. If it is outside our repository, pause and resolve that location rather than making a duplicate. If the wizard differs substantially, use its exact labels to ask for help.

A main rule project is the starting point for a decision service. It groups the rule work and will later contain decision operations and deployment configuration. We only need one main rule project for this small application.

Reference: [IBM — Create a main rule project](https://www.ibm.com/docs/en/odm/9.6.0?topic=gsbr-task-1-designing-main-rule-project-in-decision-service).

## 7. Tell the rule project which Java XOM to use

1. Right-click **sampleReviewRules** → **Properties**.
2. Select **Java Execution Object Model**.
3. Under **Required Java projects**, check **sampleReviewXOM**.
4. Click **Apply and Close**.
5. Reopen the same properties page and confirm the selection was saved.

Select our learning XOM only. The existing `Nerds XOM` belongs to a different application.

This connection lets Rule Designer use the Java project's classes as an execution model. It references the Java project; it does not copy its source into the rule project. It also does not create a BOM, write rules, or deploy anything to the cloud.

If `sampleReviewXOM` is absent from the list, confirm that it is open in this workspace and is a Java project. If **Java Execution Object Model** is absent, verify that you selected the ODM rule project rather than the general repository container.

Reference: [IBM — Define a Java XOM](https://www.ibm.com/docs/en/odm/9.6.0?topic=project-defining-java-xom).

## 8. Why we create the BOM in Milestone 3

The XOM project is still empty. The useful order for this course is:

1. **Milestone 1:** understand the pieces and connect the project containers.
2. **Milestone 2:** create and compile Sample.java and run a Java demonstration.
3. **Milestone 3:** generate the BOM from Sample and define its vocabulary.
4. **Milestone 4:** write and execute the first ODM rule.

Understanding the BOM is part of this lesson; generating it is not required to complete Milestone 1. Later, the BOM wizard will use our compiled model classes. We will select the model classes, not the demo package or all JRE classes.

Reference: [IBM — Create a BOM entry from a XOM](https://www.ibm.com/docs/en/odm/9.6.0?topic=entries-creating-bom-entry-from-xom).

## 9. Check understanding and finish

Try answering before reading the answers:

1. Where is the QC value for one particular sample stored?
2. What makes a phrase in a rule correspond to a Java property?
3. If the classification threshold changes from 10 to 12, which part normally changes?
4. Does checking a Java project in the XOM properties create the BOM?
5. Does pushing this repository to GitHub deploy the rules?

Answers:

1. In a Sample object, an instance of a class in our Java XOM.
2. Vocabulary refers to a BOM element, and the BOM-to-XOM mapping connects it to the executable model.
3. The rule or decision table containing that threshold.
4. No. The BOM is generated separately after the relevant Java classes exist.
5. No. Git push, Decision Center publication, and runtime deployment are separate operations.

Completion checklist:

- [ ] I can explain XOM, BOM, vocabulary, and rules using the Sample example.
- [ ] sampleReviewXOM exists in the repository and is open in Eclipse.
- [ ] sampleReviewRules exists in the repository and is open in Eclipse.
- [ ] sampleReviewRules lists sampleReviewXOM under Required Java projects.
- [ ] I understand why there is no Sample BOM yet.
- [ ] I checked the Problems view for issues associated with the learning projects.
- [ ] I reviewed and committed the intended setup changes and lesson notes.

Inspect the Resource and Path columns in Problems to distinguish learning-project issues from the existing NERDS project's errors. Empty rule scaffolding is not yet a runnable decision service; do not attempt deployment at this checkpoint.

In Git Staging select `my-odm-lib`. Review the rule-project configuration and learning documents. Keep the configuration files created by the ODM wizard; generated Java classes remain ignored. Suggested commit: `Create Sample Review rule project and link XOM`.

## My learning notes

- Date completed:
- XOM in my own words:
- BOM in my own words:
- How a rule reaches the Java object:
- Project locations checked:
- Setup issue and resolution:
- Commit or pull request:
- Questions:

When the checklist is complete, continue to [Milestone 2 — Build the Java XOM](milestone-02-java-xom.md).
