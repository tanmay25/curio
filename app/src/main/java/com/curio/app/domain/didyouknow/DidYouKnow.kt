package com.curio.app.domain.didyouknow

object DidYouKnow {

    val facts = listOf(
        "Honeybees can recognize human faces! 🐝",
        "A group of flamingos is called a 'flamboyance'. 🦩",
        "Octopuses have three hearts and blue blood. 🐙",
        "A bolt of lightning is five times hotter than the surface of the Sun! ⚡",
        "Sharks are older than trees — they've been around for 450 million years. 🦈",
        "Bananas are technically berries, but strawberries are not! 🍌",
        "The Eiffel Tower grows about 6 inches taller in summer due to heat. 🗼",
        "There are more stars in the universe than grains of sand on all Earth's beaches. ✨",
        "A snail can sleep for up to 3 years. 🐌",
        "Cows have best friends and get stressed when separated. 🐄",
        "A group of crows is called a 'murder'. 🐦‍⬛",
        "Cleopatra lived closer in time to the Moon landing than to the building of the pyramids. 🏛️",
        "Wombat poop is cube-shaped — the only animal whose waste has corners! 🟫",
        "Butterflies taste with their feet. 🦋",
        "Polar bears have black skin under their white fur! 🐻‍❄️",
        "An astronaut grows up to 2 inches taller in space due to spine expansion. 🚀",
        "A day on Venus is longer than a year on Venus. 🌍",
        "The human nose can detect over 1 trillion different smells. 👃",
        "Elephants are the only animals that can't jump. 🐘",
        "A group of owls is called a 'parliament'. 🦉"
    )

    fun random(): String = facts.random()
}
