package io.github.fugeekies.trombine.data

import io.github.fugeekies.trombine.domain.*
import java.io.File
import java.nio.file.Files
import kotlin.random.Random
import kotlin.test.*

class FriendsFileTest {
    private val directory: File = Files.createTempDirectory("trombine").toFile()
    private val repository = FileFriendRepository(directory)
    private val friends = List(30) {
        Friend(
            "f$it", "Zoé \"$it\"", "n", Birthday(1 + it % 28, 1 + it % 12, if (it % 2 == 0) null else 1990), CardColor.entries[it % 6],
            Look.random(Random(it)), DetailKind.entries.filter { it.forPeople }.map { k -> Detail(k, "ligne\n$k", 0x1f6b4a.takeIf { _ -> k == DetailKind.COLOR }, it % 3 == 0) },
        )
    }.link("f1", "f2", listOf(LinkKind.PARENT, LinkKind.CLOSE_FRIENDS)).link("f7", "f1", listOf(LinkKind.COUPLE))

    @AfterTest fun clean() { directory.deleteRecursively() }

    @Test fun `what is saved is read back`() {
        assertEquals(LoadedFriends(emptyList()), repository.load())
        repository.save(emptyList())
        repository.save(friends)
        assertEquals(LoadedFriends(friends), FileFriendRepository(directory).load())
        assertEquals(listOf("friends.json"), directory.list()!!.toList())
    }

    @Test fun `a damaged file is set aside`() {
        File(directory, "friends.json").writeText("{\"app\":\"trom")
        assertTrue(repository.load().damaged)
        assertTrue(directory.list()!!.single().startsWith("friends-damaged-"))
    }

    @Test fun `other files are refused`() {
        for (text in listOf("", "[]", "{}", "null", "{\"app\":\"other\",\"version\":1,\"friends\":[]}", "{\"app\":\"trombine\",\"version\":4,\"friends\":[]}")) {
            assertFailsWith<UnreadableBackupException>(text) { FriendsJson.read(text) }
        }
    }

    @Test fun `unknown options fall back without losing the text`() {
        val text = FriendsJson.write(listOf(Friend("a", details = listOf(Detail(DetailKind.HOBBY, "Vélo")))))
            .replace("\"hobby\"", "\"later\"").replace("\"short\"", "\"later\"").replace("172", "999")
        val friend = FriendsJson.read(text).single()
        assertEquals(Detail(DetailKind.NOTE, "Vélo"), friend.details.single())
        assertEquals(Look(height = 200), friend.look)
    }

    @Test fun `a link of a later version is left out`() {
        val linked = listOf(Friend("a"), Friend("b")).link("a", "b", listOf(LinkKind.COUSIN))
        assertEquals(listOf(Friend("a"), Friend("b")), FriendsJson.read(FriendsJson.write(linked).replace("cousin", "later")))
    }

    @Test fun `animals are read back, with their look and the person they live with`() {
        val pets = List(20) { Friend("p$it", "Biscotte", breed = "Beagle", pet = PetLook.random(Random(it)), details = listOf(Detail(DetailKind.CARE, "Vaccin"), Detail(DetailKind.VET, "02"))) }
        val all = (friends + pets).link("p3", "f1", listOf(LinkKind.HUMAN))
        assertEquals(all, FriendsJson.read(FriendsJson.write(all)))
        assertTrue("\"version\": 2" in FriendsJson.write(all) && "\"version\": 1" in FriendsJson.write(friends))
    }

    @Test fun `the sheet of the user is read back, and never doubled`() {
        val all = (friends + Friend("p", pet = PetLook()) + Friend("me", "Camille", me = true)).link("me", "f1", listOf(LinkKind.COUPLE)).link("p", "me", listOf(LinkKind.HUMAN))
        val text = FriendsJson.write(all)
        assertEquals(all, FriendsJson.read(text))
        assertTrue("\"version\": 3" in text)
        assertNull(FriendsJson.read(FriendsJson.write(friends)).me)
        val two = FriendsJson.read(FriendsJson.write(listOf(Friend("a", me = true), Friend("b", me = true))))
        assertEquals(listOf(Friend("a", me = true), Friend("b")), two)
    }

    @Test fun `the family of an animal is read back, and refused by the versions that would lose it`() {
        val pets = listOf(Friend("p", pet = PetLook()), Friend("q", pet = PetLook()))
        val withPerson = (friends + pets).link("p", "f1", listOf(LinkKind.PARENT, LinkKind.CLOSE_FRIENDS, LinkKind.HUMAN))
        val betweenPets = (friends + pets).link("p", "q", listOf(LinkKind.CHILD))
        for (all in listOf(withPerson, betweenPets)) {
            val text = FriendsJson.write(all)
            assertEquals(all, FriendsJson.read(text))
            assertTrue("\"version\": 3" in text)
        }
    }

    @Test fun `what an animal cannot have falls back`() {
        val text = FriendsJson.write(listOf(Friend("p", pet = PetLook(Species.CAT, PetEars.TUFTED), details = listOf(Detail(DetailKind.CARE, "Vaccin")))))
        val read = FriendsJson.read(text.replace("\"cat\"", "\"hamster\"").replace("\"care\"", "\"size\"")).single()
        assertEquals(PetLook(Species.HAMSTER), read.pet)
        assertEquals(listOf(Detail(DetailKind.NOTE, "Vaccin")), read.details)
    }

    @Test fun `important dates are read back, whole or not`() {
        val dates = listOf(MomentDate(2019, 8, 12), MomentDate(2019, 8), MomentDate(2019, season = Season.WINTER), MomentDate(2019))
        val all = dates.foldIndexed(friends) { i, list, date -> list.withMoment(Moment("m$i", "Été \"$i\"", date), listOf("f1", "f${i + 2}")) }
        assertEquals(all, FriendsJson.read(FriendsJson.write(all)))
        assertTrue("\"version\": 3" in FriendsJson.write(all))
        assertEquals(friends, FriendsJson.read(FriendsJson.write(friends)))
    }

    @Test fun `what cannot be read in a date never loses its title`() {
        fun read(date: MomentDate, old: String, new: String): Friend =
            FriendsJson.read(FriendsJson.write(listOf(Friend("a", moments = listOf(Moment("m", "Corse", date))))).also { assertTrue(old in it) }.replace(old, new)).single()
        assertEquals(MomentDate(2019), read(MomentDate(2019, season = Season.SUMMER), "\"summer\"", "\"later\"").moments.single().date)
        assertEquals(MomentDate(2019, 8), read(MomentDate(2019, 8, 12), "\"day\": 12", "\"day\": 45").moments.single().date)
        assertEquals(MomentDate(2019), read(MomentDate(2019, 8), "\"month\": 8", "\"month\": 13").moments.single().date)
        val lost = read(MomentDate(2019), "\"year\": 2019", "\"year\": 3")
        assertEquals(emptyList<Moment>() to listOf(Detail(DetailKind.NOTE, "Corse")), lost.moments to lost.details)
    }
}
