package space.abhijithkm.shoppinglist.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import space.abhijithkm.shoppinglist.R

/** The repository on a real (in-memory) Room database, with the real default categories. */
@RunWith(AndroidJUnit4::class)
class RepositoryTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repo: RoomShoppingRepository
    private var now = 1_000L

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = AppDatabase.inMemory(context)
        repo = RoomShoppingRepository(db) { now++ }
    }

    @After
    fun tearDown() {
        db.close()
    }

    private suspend fun categories() = repo.observeCategories().first()
    private suspend fun fallback() = categories().single { it.isFallback }
    private suspend fun categoryNamed(name: String) = categories().single { it.name == name }

    @Test
    fun defaultCategoriesAreSeededWithOtherLast() = runBlocking {
        val all = categories()
        assertEquals(11, all.size)
        assertEquals(context.getString(R.string.cat_other), all.last().name)
        assertTrue(all.last().isFallback)
        assertEquals(1, all.count { it.isFallback })
        assertEquals(all.size, all.map { it.name.lowercase() }.toSet().size)
    }

    @Test
    fun listSummaryCountsTotalAndOpenItems() = runBlocking {
        val listId = repo.createList("Weekly")
        val other = fallback().id
        val milk = repo.addItem(listId, "Milk", "", other)
        repo.addItem(listId, "Bread", "1", other)
        repo.addItem(listId, "Eggs", "12", other)
        repo.setChecked(milk, true)

        val summary = repo.observeListSummaries().first().single()
        assertEquals("Weekly", summary.name)
        assertEquals(3, summary.totalCount)
        assertEquals(2, summary.openCount)
    }

    @Test
    fun aPriorityListComesFirst_andItsOpenItemsAreInShoppingOrder() = runBlocking {
        val older = repo.createList("Party")
        repo.createList("Weekly")
        val other = fallback().id
        repo.addItem(older, "Candles", "", other)
        val plates = repo.addItem(older, "Plates", "", other)
        repo.addItem(older, "Milk", "2 l", categoryNamed(context.getString(R.string.cat_dairy)).id)
        repo.setChecked(plates, true)
        assertTrue(repo.observePinnedRows().first().isEmpty())

        repo.setPriority(older, true)

        assertEquals(listOf("Party", "Weekly"), repo.observeListSummaries().first().map { it.name })
        val rows = repo.observePinnedRows().first()
        assertEquals(listOf("Milk", "Candles"), rows.map { it.itemName })
        assertEquals("2 l", rows.first().quantity)
        assertEquals(3, rows.first().totalCount)
    }

    @Test
    fun newestListComesFirst() = runBlocking {
        repo.createList("First")
        repo.createList("Second")
        assertEquals(listOf("Second", "First"), repo.observeListSummaries().first().map { it.name })
    }

    @Test
    fun deletingACategoryMovesItsItemsToOther() = runBlocking {
        assertTrue(repo.addCategory("Pets"))
        val pets = categoryNamed("Pets")
        val listId = repo.createList("Weekly")
        repo.addItem(listId, "Dog food", "", pets.id)

        assertTrue(repo.deleteCategory(pets.id))

        assertTrue(categories().none { it.id == pets.id })
        assertEquals(fallback().id, repo.observeItems(listId).first().single().categoryId)
    }

    @Test
    fun theOtherCategoryCannotBeDeleted() = runBlocking {
        val other = fallback()
        assertFalse(repo.deleteCategory(other.id))
        assertEquals(other, fallback())
    }

    @Test
    fun categoryNamesAreUniqueIgnoringCase() = runBlocking {
        assertTrue(repo.addCategory("Pets"))
        assertFalse(repo.addCategory("pets"))
        assertFalse(repo.addCategory("PETS"))
        val bakery = context.getString(R.string.cat_bakery)
        assertFalse(repo.addCategory(bakery.lowercase()))
    }

    @Test
    fun aCategoryCanBeRenamedToADifferentCaseOfItself() = runBlocking {
        repo.addCategory("Pets")
        val pets = categoryNamed("Pets")
        assertTrue(repo.renameCategory(pets.id, "PETS"))
        assertEquals("PETS", categories().single { it.id == pets.id }.name)
    }

    @Test
    fun aCategoryCannotBeRenamedToAnotherCategorysName() = runBlocking {
        repo.addCategory("Pets")
        val pets = categoryNamed("Pets")
        assertFalse(repo.renameCategory(pets.id, context.getString(R.string.cat_bakery)))
        assertEquals("Pets", categories().single { it.id == pets.id }.name)
    }

    @Test
    fun newCategoriesComeBeforeOther() = runBlocking {
        repo.addCategory("Pets")
        val all = categories()
        assertEquals("Pets", all[all.size - 2].name)
        assertTrue(all.last().isFallback)
    }

    @Test
    fun deletingAListRemovesItsItems() = runBlocking {
        val listId = repo.createList("Weekly")
        repo.addItem(listId, "Milk", "", fallback().id)

        val deleted = repo.deleteList(listId)

        assertNotNull(deleted)
        assertTrue(repo.observeListSummaries().first().isEmpty())
        assertTrue(repo.observeItems(listId).first().isEmpty())
        assertNull(repo.observeList(listId).first())
    }

    @Test
    fun deletingAMissingListGivesNull() = runBlocking {
        assertNull(repo.deleteList(12345))
    }

    @Test
    fun restoringAListBringsBackItsItemsWithTheSameIds() = runBlocking {
        val listId = repo.createList("Weekly")
        val milk = repo.addItem(listId, "Milk", "2 L", fallback().id)
        val bread = repo.addItem(listId, "Bread", "", fallback().id)
        repo.setChecked(bread, true)

        repo.restoreList(checkNotNull(repo.deleteList(listId)))

        assertEquals("Weekly", repo.observeList(listId).first()?.name)
        val items = repo.observeItems(listId).first().sortedBy { it.id }
        assertEquals(listOf(milk, bread), items.map { it.id })
        assertEquals("2 L", items[0].quantity)
        assertTrue(items[1].checked)
    }

    @Test
    fun anItemRestoredAfterItsCategoryWasDeletedLandsInOther() = runBlocking {
        repo.addCategory("Pets")
        val pets = categoryNamed("Pets")
        val listId = repo.createList("Weekly")
        val itemId = repo.addItem(listId, "Dog food", "", pets.id)
        val item = repo.observeItems(listId).first().single()
        repo.deleteItem(itemId)
        repo.deleteCategory(pets.id)

        repo.restoreItems(listOf(item))

        assertEquals(fallback().id, repo.observeItems(listId).first().single().categoryId)
    }

    @Test
    fun itemsOfAListThatNoLongerExistsAreNotRestored() = runBlocking {
        val listId = repo.createList("Weekly")
        repo.addItem(listId, "Milk", "", fallback().id)
        val item = repo.observeItems(listId).first().single()
        repo.deleteList(listId)

        repo.restoreItems(listOf(item))

        assertTrue(repo.observeItems(listId).first().isEmpty())
    }

    @Test
    fun removeCheckedDeletesOnlyCheckedItemsAndReturnsThem() = runBlocking {
        val listId = repo.createList("Weekly")
        val other = fallback().id
        val milk = repo.addItem(listId, "Milk", "", other)
        repo.addItem(listId, "Bread", "", other)
        repo.setChecked(milk, true)

        val removed = repo.removeChecked(listId)

        assertEquals(listOf("Milk"), removed.map { it.name })
        assertEquals(listOf("Bread"), repo.observeItems(listId).first().map { it.name })
    }

    @Test
    fun uncheckAllClearsEveryTick() = runBlocking {
        val listId = repo.createList("Weekly")
        val other = fallback().id
        repo.setChecked(repo.addItem(listId, "Milk", "", other), true)
        repo.setChecked(repo.addItem(listId, "Bread", "", other), true)

        repo.uncheckAll(listId)

        assertTrue(repo.observeItems(listId).first().none { it.checked })
    }

    @Test
    fun updateItemChangesNameQuantityAndCategory() = runBlocking {
        repo.addCategory("Pets")
        val pets = categoryNamed("Pets")
        val listId = repo.createList("Weekly")
        val id = repo.addItem(listId, "Milk", "", fallback().id)

        repo.updateItem(id, "Dog food", "3 kg", pets.id)

        val item = repo.observeItems(listId).first().single()
        assertEquals("Dog food", item.name)
        assertEquals("3 kg", item.quantity)
        assertEquals(pets.id, item.categoryId)
    }

    @Test
    fun renameListChangesOnlyTheName() = runBlocking {
        val listId = repo.createList("Weekly")
        repo.addItem(listId, "Milk", "", fallback().id)

        repo.renameList(listId, "Party")

        assertEquals("Party", repo.observeList(listId).first()?.name)
        assertEquals(1, repo.observeItems(listId).first().size)
    }
}
