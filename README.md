# Music Playlist Manager (3 Classes + ArrayList)

## Objective
In this mini project, you will build a simple playlist system like you might see in a music app.

You will practice:
- writing classes from a specification
- declaring fields (instance variables)
- writing constructors
- writing method headers and implementing methods
- using an `ArrayList` (add, search, remove, size)
- using control structures (`if`, `else`, loops)

---

## Files You Will Create / Complete

You will create and complete these 3 files:

- `src/main/java/Listener.java`
- `src/main/java/Song.java`
- `src/main/java/Playlist.java`

(Use the **default package** — do not add a `package` line.)

---

## The Scenario

A `Listener` plays songs from a `Playlist`.

- Each `Song` has a title, artist, and length in seconds.
- A `Playlist` stores songs in an `ArrayList<Song>`.
- When a song is successfully played:
    - the listener’s total listening time increases
    - the song is removed from the playlist
    - a “Play Number” receipt is returned (and increments)

---

# Class Requirements

## Class 1: Listener

### Fields (instance variables)
Your `Listener` class must store:
- `name` (String)
- `secondsListened` (int)

### Constructor
```java
public Listener(String name)
```
**When a Listener is created:**
- `name` is set from the parameter
- `secondsListened` is **initialized** to `0`

### Methods
Write these methods exactly:
```java
public String getName()
public int getSecondsListened()
public void addSecondsListened(int amount)
```
**Rules**
- addSecondsListened(amount) adds only if amount > 0

## Class 2: Song
### Fields (instance variables)
**Your Song class must store:**
- `title` (`String`)
- `artist` (`String`)
- `lengthSeconds` (`int`)

### Constructor
```java
public Song(String title, String artist, int lengthSeconds)
```

**When a Song is created:**
- all fields are set from parameters

### Methods
```java
public String getTitle()
public String getArtist()
public int getLengthSeconds()
```

## Class 3: Playlist
### Fields (instance variables)
**Your Playlist class must store:**
- `songs` (`ArrayList<Song>`)
- `nextPlayNumber` (`int`)

### Constructor
```java
public Playlist()
```
**When created:**
- `songs` starts as an empty `ArrayList`
- `nextPlayNumber` is **initialized** to `501`

### Methods
```java
public void addSong(Song song)
```
- if **song** is **null**, do nothing
- otherwise **add** it to the playlist

```java
public int getSongCount()
```
- Returns how many songs are currently in the playlist

```java
public Song findSong(String title)
```
- return the first `song` whose title matches
- if `title` is `null`, return `null`
- if not found, return `null`

```java
public String playSong(Listener listener, String title)
```
- Invalid listener
- - if listener is `null`, return `"Invalid Listener"`
- Song not found
- - if no `song` in the playlist has that title, return `"Song Not Found"`
- - (this includes if title is null)
- Success
- - add the song’s `lengthSeconds` to the listener (using `addSecondsListened`(`int`))
- - remove that `song` from the playlist
- - return this exact format: `"Play 501: <ListenerName> played <SongTitle> by <Artist> (+<seconds>s)"`
- - Example: `"Play 501: Luna played Neon Nights by DJ Binary (+210s)"`
- - then increment `nextPlayNumber` by `1` (so the next success is `502`, etc.)

Important:
- If playSong fails, the play number should NOT change.
- If playSong fails, the playlist should NOT change.

```java
public String getPlaylistSummary()
``` 
- If the playlist is empty, return: "No songs in playlist"
- Otherwise return a multi-line string exactly like:
```java
Playlist:
1) Neon Nights - DJ Binary (210s)
2) Loop Dreams - ArrayList (180s)
```

**Notes**
- Follow method names and parameter lists exactly.
- Your code will be tested automatically.