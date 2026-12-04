# Mosaic Analysis 1.1.1

Analysis now handles delegated Tiles on Kotlin 2.5.0. You can keep using
`val page by singleTile { … }` when upgrading Kotlin. Missing dependencies
still fail verification, and unresolved calls still report `UNVERIFIED`.

Update the `org.buildmosaic.analysis` Gradle plugin to 1.1.1. Mosaic Runtime is
unchanged. See the [compatibility reference](https://buildmosaic.org/reference/compatibility/)
for the verified Kotlin and Runtime combinations.
