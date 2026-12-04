package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.ClipFileStore

/** The fake keeps the same promises as the file adapter (FileClipStoreTest). */
class FakeClipFileStoreTest : ClipFileStoreContract() {
    override fun createStore(files: Map<String, Long>): ClipFileStore = FakeClipFileStore(files)
}
