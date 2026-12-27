# Java Networking and Search

Six Java projects explore how data moves between programs. Start by checking an IPv4 header, then try the same text search locally, over HTTP, through a TCP connection, and with two messaging libraries.

| Project No. | Project | Level | What you can do |
| ---: | --- | --- | --- |
| 1 | [IPv4 Checksum](ipv4-checksum/) | Easy | Compare a header’s stored checksum with the calculated value. |
| 2 | [Local Search](local-search/) | Easy | Index text files and rank matches by word count. |
| 3 | [REST Search](rest-search/) | Medium | Index a directory and query it with JSON requests. |
| 4 | [TCP Search](tcp-search/) | Medium | Send text commands over a persistent socket. |
| 5 | [gRPC Search](grpc-search/) | Hard | Send document word counts to a server using Protocol Buffers. |
| 6 | [ZeroMQ Search](zeromq-search/) | Hard | Route requests through a broker to a pool of workers. |

## What should a search return?

The [sample collection](sample-data/documents/) has three short documents. Search for the word **search** after indexing them once. Each of the five engines returns the same two files. Both contain two matches, so either can appear first.

```text
indexing.txt     2
networking.txt   2
```

The original local search run below used a larger collection. It shows the ten highest counts for the query `cats AND dogs`. The local engine adds the counts for each term, so a file can rank even if it contains only one of them.

![Local console showing ranked matches for cats and dogs](local-search/search-results.png)

## How do I run a project?

Use JDK 21 and Maven 3.9. Each folder has its own `pom.xml`. Open a terminal in the linked project folder and run `mvn test` to compile it and run any tests. The gRPC build also generates Java classes from the [service definition](grpc-search/src/main/proto/fileretrieval.proto).

The examples below use PowerShell. For projects with a server and a client, open two terminals in the same project folder. Run one server at a time because TCP, gRPC and ZeroMQ share port 3000. Enter `quit` in the server console when you finish.

### 1. How can I check an IPv4 header?

From `ipv4-checksum`, run the four JUnit tests and try the supplied binary headers.

```powershell
mvn test
java -cp target/classes com.networking.checksum.IPChecksum src/test/resources/goodchecksum.bin
java -cp target/classes com.networking.checksum.IPChecksum src/test/resources/badchecksum.bin
```

The valid header exits silently with code 0. The invalid header exits with code 1 and prints the stored value `0xc7f` and the calculated value `0xc8f`. Use a file containing just the IPv4 header.

### 2. How do I search from the console?

From `local-search`, run `mvn compile exec:java`. Enter these commands at the prompt.

```text
index ../sample-data
search search
quit
```

The first word in `search search` is the command. The second is the word to find. Try `search network` to see a different ranking.

### 3. How do I search over HTTP?

Start the server from `rest-search`.

```powershell
mvn compile exec:java "-Dexec.mainClass=com.fileretrieval.AppInterface" "-Dexec.args=src/main/resources/config.json"
```

In a second terminal, submit the folder path and then the query. The server reads the folder relative to its own working directory.

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:30000/index -ContentType application/json -Body '{"dataset_path":"../sample-data"}'
Invoke-RestMethod -Method Post -Uri http://localhost:30000/search -ContentType application/json -Body '{"query":"search"}'
```

The response lists the matching filenames under `top_files`.

### 4. How do I send the same query over TCP?

From `tcp-search`, start the listener. The entry point for this server lives in the Java package named `client`.

```powershell
mvn compile exec:java "-Dexec.mainClass=com.fileretrieval.client.AppInterface" "-Dexec.args=src/main/resources/config.json"
```

In the second terminal, use a single connection so the search can use the index created in that session.

```powershell
$client = [System.Net.Sockets.TcpClient]::new('localhost', 3000)
try {
    $stream = $client.GetStream()
    $writer = [System.IO.StreamWriter]::new($stream)
    $reader = [System.IO.StreamReader]::new($stream)
    $writer.WriteLine('index ../sample-data')
    $writer.WriteLine('search search')
    $writer.WriteLine('quit')
    $writer.Flush()
    $reader.ReadToEnd()
} finally {
    $client.Dispose()
}
```

### 5. How does the gRPC client build an index?

The client counts words in each file and sends the counts to the server. From `grpc-search`, start the server first.

```powershell
mvn compile exec:java "-Dexec.mainClass=com.fileretrieval.server.FileRetrievalEngineServer" "-Dexec.args=src/main/resources/config.json"
```

Start the client in a second terminal after the server begins listening.

```powershell
mvn exec:java "-Dexec.mainClass=com.fileretrieval.client.FileRetrievalEngineClient"
```

Enter the server address at the first prompt, then run the commands.

```text
localhost:3000
index ../sample-data
search search
quit
```

### 6. How does ZeroMQ distribute requests?

The server uses a ROUTER and a DEALER socket to pass requests to four workers. Start the server from `zeromq-search`.

```powershell
mvn compile exec:java "-Dexec.mainClass=com.fileretrieval.server.AppInterface"
```

Start the client in the second terminal.

```powershell
mvn exec:java "-Dexec.mainClass=com.fileretrieval.client.AppInterface"
```

Point this client directly at the folder containing the text files. It reads one directory level.

```text
connect localhost 3000
index ../sample-data/documents
search search
quit
```

## Copyright

Copyright © 2026 Saurav Singh. All rights reserved for original contributions to this collection.
