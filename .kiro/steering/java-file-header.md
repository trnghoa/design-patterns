---
inclusion: fileMatch
fileMatchPattern: "**/*.java"
---
# Java File Header Template (this project)

This is a personal project, not an esoft project. This rule replaces the global
java-file-header rule for this workspace. Never write "esoft" anywhere in this project.

When creating new Java files, ALWAYS include this exact file header at the top of the file
(before the package statement):

```java
/*
 * @(#)<FileName>.java
 *
 * Copyright 2026 by hoa.tn.
 * All rights reserved.
 */
```

And include this Javadoc block above the class/interface/enum declaration:

```java
/**
 *
 * @author hoa.tn
 * @since 1.0
 */
```

Replace `<FileName>` with the actual file name (without the `.java` extension).
