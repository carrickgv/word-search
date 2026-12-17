package app.wordseeker.data

import app.wordseeker.game.Difficulty
import app.wordseeker.game.PuzzleGenerator
import app.wordseeker.game.Puzzle
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.random.Random

data class Category(val id: String, val name: String, val emoji: String, val words: List<String>)

private fun cat(id: String, name: String, emoji: String, words: String) =
    Category(id, name, emoji, words.split(',').map { it.trim() }.filter { it.isNotEmpty() })

object WordBank {

    val categories: List<Category> = listOf(
        cat("animals", "Animals", "🦁",
            "Lion, Tiger, Elephant, Giraffe, Zebra, Monkey, Kangaroo, Koala, Panda, Rhino, Hippo, Cheetah, Leopard, " +
                "Gorilla, Wolf, Fox, Bear, Moose, Beaver, Otter, Raccoon, Squirrel, Rabbit, Hedgehog, Badger, Camel, " +
                "Llama, Bison, Jaguar, Lemur, Sloth, Armadillo, Meerkat, Hyena, Antelope, Gazelle, Lynx, Skunk, Polar Bear, Chipmunk"),
        cat("ocean", "Ocean Life", "🐠",
            "Shark, Whale, Dolphin, Octopus, Squid, Jellyfish, Starfish, Seahorse, Coral, Crab, Lobster, Shrimp, " +
                "Clam, Oyster, Urchin, Stingray, Turtle, Seal, Walrus, Orca, Narwhal, Manatee, Eel, Anemone, Plankton, " +
                "Barracuda, Tuna, Marlin, Sardine, Pufferfish, Kelp, Reef, Tide, Lagoon, Current, Sponge, Krill, Mussel"),
        cat("fruits", "Fruits", "🍓",
            "Apple, Banana, Cherry, Grape, Lemon, Mango, Orange, Peach, Pear, Plum, Kiwi, Melon, Papaya, Guava, " +
                "Lychee, Apricot, Coconut, Fig, Lime, Date, Pineapple, Raspberry, Blueberry, Strawberry, Cranberry, " +
                "Watermelon, Grapefruit, Pomegranate, Tangerine, Nectarine, Quince, Persimmon, Avocado, Olive, Durian, Passion Fruit"),
        cat("vegetables", "Veggie Patch", "🥕",
            "Carrot, Potato, Tomato, Onion, Garlic, Pepper, Lettuce, Spinach, Kale, Cabbage, Broccoli, Cauliflower, " +
                "Celery, Cucumber, Zucchini, Pumpkin, Squash, Radish, Beet, Turnip, Parsnip, Pea, Bean, Corn, Leek, " +
                "Asparagus, Artichoke, Eggplant, Okra, Yam, Shallot, Arugula, Chard, Fennel, Ginger, Sprout"),
        cat("space", "Outer Space", "🚀",
            "Planet, Star, Comet, Asteroid, Galaxy, Nebula, Orbit, Moon, Sun, Mercury, Venus, Earth, Mars, Jupiter, " +
                "Saturn, Uranus, Neptune, Pluto, Rocket, Satellite, Astronaut, Telescope, Meteor, Eclipse, Gravity, " +
                "Cosmos, Quasar, Pulsar, Supernova, Black Hole, Light Year, Rover, Crater, Lunar, Solar, Universe, Shuttle"),
        cat("sports", "Sports", "⚽",
            "Soccer, Tennis, Golf, Hockey, Rugby, Cricket, Baseball, Football, Basketball, Volleyball, Boxing, " +
                "Karate, Judo, Fencing, Rowing, Sailing, Surfing, Skiing, Skating, Cycling, Running, Swimming, Diving, " +
                "Archery, Bowling, Darts, Badminton, Squash, Polo, Lacrosse, Wrestling, Climbing, Triathlon, Marathon, Handball"),
        cat("countries", "Countries", "🌍",
            "Canada, Mexico, Brazil, Peru, Chile, Argentina, France, Spain, Italy, Germany, Norway, Sweden, Finland, " +
                "Poland, Greece, Egypt, Kenya, Nigeria, Morocco, Ghana, India, China, Japan, Korea, Vietnam, Thailand, " +
                "Nepal, Iran, Turkey, Israel, Australia, Fiji, Ireland, Portugal, Austria, Iceland, Cuba, Jamaica, Mongolia, Denmark"),
        cat("cities", "World Cities", "🏙️",
            "Paris, London, Tokyo, Rome, Berlin, Madrid, Lisbon, Dublin, Vienna, Prague, Athens, Cairo, Nairobi, " +
                "Mumbai, Delhi, Beijing, Seoul, Sydney, Toronto, Chicago, Boston, Denver, Seattle, Miami, Havana, Lima, " +
                "Bogota, Oslo, Helsinki, Moscow, Istanbul, Dubai, Bangkok, Singapore, Manila, Jakarta, Auckland, Montreal, Venice"),
        cat("food", "Food & Treats", "🍕",
            "Pizza, Pasta, Burger, Taco, Burrito, Sushi, Ramen, Noodle, Curry, Salad, Soup, Sandwich, Pancake, Waffle, " +
                "Omelet, Bagel, Muffin, Cookie, Brownie, Donut, Cupcake, Pretzel, Popcorn, Cheese, Butter, Bread, Toast, " +
                "Dumpling, Lasagna, Risotto, Paella, Falafel, Kebab, Pudding, Custard, Waffle, Nachos, Chowder, Gelato, Crepe"),
        cat("kitchen", "In the Kitchen", "🍳",
            "Spoon, Fork, Knife, Plate, Bowl, Cup, Mug, Kettle, Teapot, Toaster, Oven, Stove, Fridge, Freezer, Blender, " +
                "Mixer, Whisk, Ladle, Spatula, Grater, Peeler, Colander, Skillet, Wok, Pan, Pot, Tongs, Apron, Napkin, " +
                "Cutting Board, Rolling Pin, Sink, Faucet, Pantry, Cupboard, Timer, Strainer, Saucepan"),
        cat("music", "Music", "🎵",
            "Guitar, Piano, Violin, Cello, Flute, Drum, Trumpet, Trombone, Saxophone, Clarinet, Harp, Banjo, Ukulele, " +
                "Tuba, Oboe, Bassoon, Harmonica, Accordion, Xylophone, Melody, Rhythm, Tempo, Chord, Harmony, Lyric, " +
                "Chorus, Verse, Opera, Jazz, Blues, Rock, Reggae, Concert, Orchestra, Symphony, Ballad, Encore, Tambourine"),
        cat("weather", "Weather", "⛅",
            "Rain, Snow, Sleet, Hail, Fog, Mist, Cloud, Thunder, Lightning, Storm, Tornado, Hurricane, Cyclone, Breeze, " +
                "Gust, Wind, Drizzle, Rainbow, Sunshine, Heatwave, Frost, Blizzard, Monsoon, Humidity, Forecast, " +
                "Climate, Drought, Flood, Typhoon, Overcast, Thermometer, Barometer, Icicle, Dew, Avalanche, Puddle"),
        cat("jobs", "Careers", "👩‍🚀",
            "Doctor, Nurse, Teacher, Lawyer, Pilot, Chef, Baker, Farmer, Plumber, Painter, Carpenter, Engineer, " +
                "Dentist, Architect, Scientist, Firefighter, Police, Soldier, Sailor, Writer, Editor, Actor, Singer, " +
                "Dancer, Artist, Banker, Cashier, Mechanic, Electrician, Librarian, Pharmacist, Surgeon, Vet, Tailor, Barber, Gardener"),
        cat("body", "Human Body", "🫀",
            "Heart, Brain, Lungs, Liver, Kidney, Stomach, Skin, Bone, Muscle, Blood, Vein, Artery, Spine, Skull, Rib, " +
                "Elbow, Knee, Ankle, Wrist, Shoulder, Finger, Thumb, Toe, Heel, Chin, Cheek, Jaw, Tongue, Tooth, Throat, " +
                "Eyebrow, Eyelash, Nostril, Forehead, Knuckle, Pelvis, Tendon, Nerve, Neuron"),
        cat("vehicles", "On the Move", "🚗",
            "Car, Bus, Truck, Train, Tram, Taxi, Bicycle, Scooter, Motorcycle, Van, Jeep, Tractor, Airplane, Helicopter, " +
                "Jet, Glider, Balloon, Blimp, Boat, Ship, Ferry, Yacht, Canoe, Kayak, Raft, Submarine, Subway, Rickshaw, " +
                "Limousine, Ambulance, Bulldozer, Forklift, Skateboard, Sled, Wagon, Caravan, Trolley"),
        cat("nature", "Great Outdoors", "🌲",
            "Forest, River, Lake, Mountain, Valley, Canyon, Desert, Island, Beach, Meadow, Prairie, Jungle, Glacier, " +
                "Volcano, Waterfall, Cave, Cliff, Hill, Pond, Stream, Marsh, Swamp, Tundra, Savanna, Oasis, Dune, Ridge, " +
                "Plateau, Delta, Fjord, Geyser, Boulder, Pebble, Moss, Fern, Pine, Oak, Maple, Willow, Birch"),
        cat("birds", "Birds", "🦜",
            "Eagle, Hawk, Falcon, Owl, Parrot, Penguin, Flamingo, Peacock, Swan, Goose, Duck, Robin, Sparrow, Finch, " +
                "Crow, Raven, Pigeon, Dove, Stork, Heron, Pelican, Gull, Puffin, Ostrich, Emu, Kiwi, Toucan, Woodpecker, " +
                "Hummingbird, Cardinal, Bluejay, Magpie, Wren, Kingfisher, Vulture, Condor, Canary, Albatross"),
        cat("dinosaurs", "Prehistoric", "🦖",
            "Raptor, Stegosaurus, Triceratops, Brachiosaurus, Diplodocus, Ankylosaurus, Velociraptor, Spinosaurus, " +
                "Allosaurus, Iguanodon, Pterodactyl, Mammoth, Fossil, Amber, Jurassic, Triassic, Cretaceous, Extinct, " +
                "Meteor, Claw, Tooth, Egg, Nest, Herbivore, Carnivore, Predator, Paleontology, Skeleton, Dig, Tar Pit, Sabertooth"),
        cat("gems", "Gems & Minerals", "💎",
            "Diamond, Ruby, Emerald, Sapphire, Topaz, Opal, Pearl, Amethyst, Garnet, Jade, Onyx, Quartz, Agate, " +
                "Turquoise, Peridot, Citrine, Jasper, Obsidian, Granite, Marble, Gold, Silver, Copper, Platinum, Bronze, " +
                "Crystal, Geode, Mineral, Ore, Nugget, Gemstone, Carat, Moonstone, Malachite, Lapis"),
        cat("myth", "Myths & Legends", "🐉",
            "Dragon, Unicorn, Phoenix, Griffin, Mermaid, Centaur, Minotaur, Cyclops, Pegasus, Hydra, Kraken, Sphinx, " +
                "Troll, Goblin, Elf, Dwarf, Giant, Fairy, Pixie, Wizard, Witch, Sorcerer, Oracle, Titan, Zeus, Thor, Odin, " +
                "Athena, Apollo, Hercules, Medusa, Valhalla, Olympus, Atlantis, Excalibur, Banshee, Yeti, Gnome"),
        cat("garden", "Garden", "🌻",
            "Rose, Tulip, Daisy, Lily, Orchid, Sunflower, Daffodil, Lavender, Poppy, Iris, Violet, Peony, Marigold, " +
                "Lilac, Jasmine, Magnolia, Dahlia, Begonia, Hibiscus, Camellia, Petunia, Carnation, Shovel, Rake, Hoe, " +
                "Trowel, Seed, Soil, Compost, Hose, Sprinkler, Greenhouse, Hedge, Bulb, Blossom, Petal, Stem, Weed"),
        cat("science", "Science Lab", "🔬",
            "Atom, Molecule, Electron, Proton, Neutron, Element, Compound, Reaction, Energy, Force, Mass, Volume, " +
                "Density, Magnet, Circuit, Battery, Voltage, Laser, Microscope, Beaker, Flask, Test Tube, Theory, " +
                "Experiment, Hypothesis, Data, Cell, Gene, Protein, Enzyme, Fossil, Physics, Chemistry, Biology, Quantum, Isotope"),
        cat("winter", "Winter Holidays", "❄️",
            "Snowman, Sleigh, Reindeer, Mittens, Scarf, Sweater, Cocoa, Candle, Lantern, Wreath, Garland, Ornament, " +
                "Tinsel, Gift, Ribbon, Carol, Chimney, Fireplace, Snowflake, Icicle, Gingerbread, Cookie, Holly, Mistletoe, " +
                "Pine Cone, Sledding, Skates, Blanket, Feast, Celebrate, Family, Twinkle, Frosty, Cozy, Igloo, Penguin"),
        cat("tech", "Tech Talk", "💻",
            "Computer, Laptop, Tablet, Phone, Screen, Keyboard, Mouse, Router, Modem, Server, Cloud, Internet, Website, " +
                "Browser, Email, Password, Download, Upload, Software, Hardware, Program, Code, Python, Kotlin, Java, " +
                "Pixel, Robot, Gadget, Battery, Charger, Bluetooth, Wireless, Database, Algorithm, Network, Cursor, Widget, App"),
    )

    fun byId(id: String): Category? = categories.firstOrNull { it.id == id }

    /** Difficulty ramps up through the week, like a newspaper puzzle. */
    fun dailyDifficulty(date: LocalDate): Difficulty = when (date.dayOfWeek) {
        DayOfWeek.MONDAY -> Difficulty.EASY
        DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY -> Difficulty.MEDIUM
        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SUNDAY -> Difficulty.HARD
        DayOfWeek.SATURDAY -> Difficulty.EXPERT
        else -> Difficulty.MEDIUM
    }

    fun dailySeed(date: LocalDate): Long = date.year * 10_000L + date.monthValue * 100 + date.dayOfMonth

    fun dailyCategory(date: LocalDate): Category {
        val rnd = Random(dailySeed(date) * 31 + 7)
        return categories[rnd.nextInt(categories.size)]
    }

    fun daily(date: LocalDate): Puzzle {
        val category = dailyCategory(date)
        return PuzzleGenerator.generate(
            title = category.name,
            categoryId = category.id,
            emoji = category.emoji,
            entries = category.words,
            difficulty = dailyDifficulty(date),
            seed = dailySeed(date),
            dailyDate = date.toString(),
        )
    }
}
