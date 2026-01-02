1️⃣ **Problem Definition**

**Goal** : Copy a large file from source → destination faster than single-threaded copy, by leveraging:

* Multiple CPU cores

* OS page cache

* Disk parallelism (SSD / NVMe)

**Constraints**:

* File size can be GBs

* Must not corrupt data

* Should handle partial failures

* Memory usage must be bounded

2️⃣ **Baseline (Single-Threaded Copy)**

**Approach**
```java
Files.copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
```

**Internals**

* Single stream

* OS buffers

* No application-level parallelism

❌ **Problems**

* Under-utilizes CPU

* Slow on SSDs

* No control over progress / resume

3️⃣ **Chunk-Based Parallel Copy (Classic Interview Approach)**

**Idea**

1. Split file into fixed-size chunks

2. Each thread copies one chunk

3. Threads write to fixed offsets

**Architecture**

```mathematica
Source File
|----chunk1----|----chunk2----|----chunk3----|

Thread-1 → chunk1 → dest[0..N]
Thread-2 → chunk2 → dest[N..2N]
Thread-3 → chunk3 → dest[2N..3N]
```