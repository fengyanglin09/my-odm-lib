# Milestone 2 — Build the Java execution object model

[Back to the learning plan](learning-plan.md#milestone-2--create-the-java-execution-object-model-xom)

Status: ready to begin. Work through this lesson in Eclipse; the examples below have not been added to your application automatically.

## What you will learn

Create a package and Java class, generate getters and setters, run a Java application, inspect Console output, and commit a small working change. By the end you will have a `Sample` object that ODM can later read and update.

XOM means **Execution Object Model**. Think of a Sample object as a filled-in application form. Java defines the available fields; ODM rules will later decide what result to write on the form. This lesson defines the data and a calculation helper. The `HOLD`, `REPEAT`, `LOW`, and `HIGH` decisions come in later lessons.

## Before starting

First complete [Milestone 1 — ODM foundations and project setup](milestone-01-odm-foundations.md), including its XOM/BOM explanation and project-linking checklist.

- Open `sampleReviewXOM` in Project Explorer and expand `src`.
- Confirm its JRE System Library is JavaSE-21 and that this project has no Java build errors.
- This demonstration runs as Java without invoking ODM. The linked rule project from Milestone 1 will use the model in later lessons.
- Use synthetic, finite numeric measurements for this lesson. Missing QC, invalid numeric values, and the eventual API input contract will need explicit treatment before deployment.

Optional Git practice: once your current changes are committed, create and check out `feature/sample-model` from your current base branch in Git Repositories. Both projects and the learning notes belong to the same repository and branch. You can also complete the lesson on your current branch if you are still learning the basics.

## Step 1 — Create the model package

1. Right-click `sampleReviewXOM/src` in Project Explorer.
2. Choose **New → Package**. If the shortcut is absent, use **New → Other → Java → Package**.
3. Enter `learning.samplereview.model` and finish.

A package groups related Java classes and gives them a unique namespace. On disk it corresponds to `src/learning/samplereview/model/`. Eclipse may display that path as one dotted package name.

## Step 2 — Create Sample

Right-click the new package, select **New → Class**, and name it `Sample`. Keep it public. Do not select the option to create a `main` method: this class represents data, and a separate class will run our demonstration.

Replace the generated contents of `Sample.java` with this starting point:

```java
package learning.samplereview.model;

public class Sample {
    private String id;
    private boolean qcPassed;
    private double[] measurements = new double[0];
    private String reviewResult = "NOT_REVIEWED";
}
```

### `id`

- **Meaning:** Identifier such as `S001`
- **Initial value:** `null` until assigned

### `qcPassed`

- **Meaning:** Whether QC passed
- **Initial value:** `false` until assigned

### `measurements`

- **Meaning:** Numeric readings
- **Initial value:** Empty array

### `reviewResult`

- **Meaning:** Output to be set by rules later
- **Initial value:** `NOT_REVIEWED`

`private` keeps direct field access inside the class. `double[]` means an array of decimal numbers. `new double[0]` creates an empty array, not an array containing a zero reading. `NOT_REVIEWED` is our initial state, not an ODM decision.

This first model uses a primitive boolean, so it cannot distinguish missing QC from explicit QC failure. Set QC explicitly in every example. We will revisit missing-input validation before exposing the service to clients.

## Step 3 — Generate getters and setters

With the Sample editor active, choose **Source → Generate Getters and Setters**. Select all four fields, keep public access, and generate the methods inside the class. Save the file.

A getter reads a value; a setter changes it. Eclipse should generate `getId`, `setId`, `isQcPassed`, `setQcPassed`, `getMeasurements`, `setMeasurements`, `getReviewResult`, and `setReviewResult`.

For example:

```java
public String getId() {
    return id;
}

public void setId(String id) {
    this.id = id;
}
```

`this.id` is the object's field. The other `id` is the argument supplied to the method. In a later lesson, these JavaBean-style accessors help ODM expose properties as business vocabulary.

Our generated array getter and setter use the same array reference. That is adequate for this small exercise; we are not building an immutable model.

## Step 4 — Add the calculation helpers

Insert these methods inside `Sample`, before the class's final closing brace and outside any other method:

```java
public int getMeasurementCount() {
    return measurements == null ? 0 : measurements.length;
}

public double calculateAverage() {
    if (getMeasurementCount() == 0) {
        throw new IllegalStateException("Cannot average a sample with no measurements");
    }

    double total = 0.0;
    for (double measurement : measurements) {
        total += measurement;
    }
    return total / measurements.length;
}
```

The count helper treats a null array as missing measurements. The average helper refuses to invent an average when there are no measurements. It can calculate an average for any nonempty array; the business requirement for exactly two readings will be enforced by ODM rules before calculation.

A method performs an operation. The `for` loop adds each reading to the total, and `return` supplies the result to the caller. These helpers contain no classification threshold and do not set the review result.

## Step 5 — Create a runnable demonstration

Create a second package under the same `src` folder named `learning.samplereview.demo`. Create a public class named `SampleDemo` in it. This time select **public static void main(String[] args)** in the class wizard.

Replace the generated contents with:

```java
package learning.samplereview.demo;

import learning.samplereview.model.Sample;

public class SampleDemo {
    public static void main(String[] args) {
        Sample sample = new Sample();
        sample.setId("S001");
        sample.setQcPassed(true);
        sample.setMeasurements(new double[] {8.0, 12.0});

        System.out.println("Sample: " + sample.getId());
        System.out.println("QC passed: " + sample.isQcPassed());
        System.out.println("Measurement count: " + sample.getMeasurementCount());
        System.out.println("Average: " + sample.calculateAverage());
        System.out.println("Review result: " + sample.getReviewResult());
    }
}
```

`new Sample()` creates one object. Java supplies a no-argument constructor because we have not declared any constructors. `import` lets the demo refer to the model class in another package. The `main` method is Java's starting point for this program.

Keep the demo in its own package. When we generate the BOM, select the model package/classes so demonstration code does not become business vocabulary. A separate test project can come later if needed.

## Step 6 — Run and explain the output

Save both files. Right-click `SampleDemo.java` and choose **Run As → Java Application**. Inspect the Console view; if it is hidden, open **Window → Show View → Console**.

Expected output:

```text
Sample: S001
QC passed: true
Measurement count: 2
Average: 10.0
Review result: NOT_REVIEWED
```

The review result should still be `NOT_REVIEWED`. We have calculated a number but have not executed any ODM rules. This is a useful distinction between preparing data and making a business decision.

## Step 7 — Try small experiments

Change only the measurement array, save, and rerun each time:

### `{8.0, 10.0}`

- **Expected count:** 2
- **Expected average behavior:** `9.0`

### `{8.0, 12.0}`

- **Expected count:** 2
- **Expected average behavior:** `10.0`

### `{10.0, 12.0}`

- **Expected count:** 2
- **Expected average behavior:** `11.0`

### `{8.0}`

- **Expected count:** 1
- **Expected average behavior:** `8.0`; a later ODM rule will request a repeat

### `{}`

- **Expected count:** 0
- **Expected average behavior:** Throws the deliberate `IllegalStateException`

### `null` passed to `setMeasurements`

- **Expected count:** 0
- **Expected average behavior:** Throws the same exception

For the null case, use `sample.setMeasurements(null)`. An exception stops this demo before the final result line. This is expected for the missing-measurement experiments. Restore `{8.0, 12.0}` when finished.

Also change QC to `false` once and observe that Java still prints `NOT_REVIEWED`. The future QC rule will set `HOLD`; the data model does not do that itself. Restore QC to `true` afterward.

## If something goes wrong

### `Sample cannot be resolved to a type`

Package declaration, import, and the location of `Sample.java`

### Getter or setter cannot be found

Save Sample and verify the accessors were generated inside the class

### No Java Application run option

Select SampleDemo, which has the exact public static main signature

### Syntax errors around a helper method

Check braces; a helper must be inside the class but outside other methods

### Exception for empty measurements

Expected validation from the helper; restore the normal two readings

### Many errors elsewhere in the workspace

Inspect the Problems view's Resource and Path columns and focus on sampleReviewXOM

## Finish and record your progress

- [ ] I can explain XOM, class, object, package, getter, and setter.
- [ ] Both Java files compile without errors in `sampleReviewXOM`.
- [ ] The normal demo prints an average of `10.0` and result `NOT_REVIEWED`.
- [ ] I tried the below/equal/above boundary inputs and the missing-measurement cases.
- [ ] I understand why exactly-two validation and result classification belong in later ODM rules.
- [ ] I reviewed the Git diff and committed the source files and any intentional learning-note changes.

Use Git Staging for `my-odm-lib`. Expect the two `.java` files; `bin/` and `.class` files should remain ignored. Suggested commit message: `Add Sample model and Java demonstration`. If using a feature branch, push it and review a pull request before merging into your base branch.

Record your own observations here after completing the exercise:

- Date completed:
- What I learned:
- Output I observed:
- Error I investigated:
- Commit or pull request:
- Questions:

Next: generate the BOM and vocabulary in Milestone 3, using the rule project linked in Milestone 1.

## References

- [Eclipse — New Java Class wizard](https://help.eclipse.org/latest/topic/org.eclipse.jdt.doc.user/reference/ref-wizard-class.htm)
- [Eclipse — Generate getters and setters](https://help.eclipse.org/latest/topic/org.eclipse.jdt.doc.user/reference/ref-dialog-gettersetter.htm)
- [Eclipse — Launch a Java program](https://help.eclipse.org/latest/topic/org.eclipse.jdt.doc.user/tasks/task-launching_java_program.htm)
- [IBM ODM — Define a Java XOM](https://www.ibm.com/docs/en/odm/9.6.0?topic=project-defining-java-xom)
