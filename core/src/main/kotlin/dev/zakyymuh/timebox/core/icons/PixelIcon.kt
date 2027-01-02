package dev.zakyymuh.timebox.core.icons

/** [length] pixels of one colour in row [y], starting at column [x]; [argb] is opaque. */
data class PixelRun(val x: Int, val y: Int, val length: Int, val argb: Long)

/**
 * papacti's 8-bit icons: [SIZE] by [SIZE] pixels, one character a pixel, coloured by
 * [PALETTE] ('.' is see-through). They keep their colours in light and dark, so they are
 * never tinted.
 */
enum class PixelIcon(art: String) {
    /** The Sale page. */
    SALE(
        """
        .......kkkkkkk..
        ......krrrrrrrk.
        .....krrrrrrrrk.
        ....krprrrrwwrk.
        ...krprrrrrwwrk.
        ..krprrrrrrrrrk.
        .krprrrrrrrrrrk.
        krprrwrrwrrrrrk.
        krrrrrrwrrrrrRk.
        .krrrrwrrrrrRk..
        ..krrwrrwrrRk...
        ...krrrrrrRk....
        ....krrrrRk.....
        .....krrRk......
        ......kRk.......
        .......k........
        """,
    ),

    /** The Collection page. */
    COLLECTION(
        """
        .......kk.......
        ......kppk......
        .....kpyypk.....
        ...k..kppk..k...
        ..klk.kggk.klk..
        ..kglkkggkklgk..
        ..kgglklgklggk..
        ...kgggllggGk...
        ...kkggggGGkk...
        ..kttttttttttk..
        ..ktttttttttTk..
        ...kttttttTTk...
        ...ketttttTTk...
        ....kttttTTk....
        ....kTTTTTTk....
        .....kkkkkk.....
        """,
    ),

    /** The Menu page. */
    MENU(
        """
        .kkkkkk.kkkkkk..
        kggggggkppppppk.
        kgllgggkpwwpppk.
        kglggggkpwppppk.
        kggggggkppppppk.
        kgggggGkpppppPk.
        kggggGGkppppPPk.
        .kkkkkk.kkkkkk..
        kyyyyyykvvvvvvk.
        kyeeyyykvccvvvk.
        kyeyyyykvcvvvvk.
        kyyyyyykvvvvvvk.
        kyyyyyYkvvvvvVk.
        kyyyyYYkvvvvVVk.
        .kkkkkk.kkkkkk..
        ................
        """,
    ),

    /** Watering schedule. */
    WATERING(
        """
        ................
        ....kkkk........
        ...kbbbbk...kk..
        ..kbbkkbbk.kcck.
        ..kbk..kbkkcbbk.
        ..kbkkkkbkkbbk..
        .kcccccccckbbk..
        .kbcbbbbbBbbBk..
        .kbcbbbbbBbBk...
        .kbbbbbbbBBk....
        .kbbbbbbbBk.....
        .kbbbbbbbBk.....
        .kbbbbbbbBk.....
        .kBBBBBBBBk.....
        ..kkkkkkkk......
        ................
        """,
    ),

    /** Lighting. */
    LIGHT(
        """
        .......kk.......
        ......kook......
        ...kk.kook.kk...
        ..kookkkkkkook..
        ..kokyyyyyykok..
        ...kyyyyyyyyk...
        .kkkyeeyyyyykkk.
        kookyeyyyyyYkook
        kookyyyyyyyYkook
        .kkkyyyyyyyYkkk.
        ...kyyyyyyYYk...
        ..kokyyyYYYkok..
        ..kookkkkkkook..
        ...kk.kook.kk...
        ......kook......
        .......kk.......
        """,
    ),

    /** Soil water. */
    SOIL(
        """
        .......k........
        ......kbk.......
        .....kbbbk......
        ....kbcbbbk.....
        ....kbcbbBk.....
        ....kbbbBBk.....
        .....kBBBk......
        .kkkkkkkkkkkkkk.
        kgglgggglgggglgk
        knGnnGnnnGnnGnnk
        knnnnnennnnnnnnk
        knnennnnnnnennNk
        kNNNNNNNNeNNNNNk
        kNeNNNNNNNNNNeNk
        kNNNNNNNNNNNNNNk
        .kkkkkkkkkkkkkk.
        """,
    ),

    /** Breeding. */
    BREEDING(
        """
        ................
        ...kkk....kkk...
        ..krrrk..krrrk..
        .krpprrkkrrrrrk.
        krpwprrrrrrrrrrk
        krpprrrrrrrrrrrk
        krrrrrrrrrrrrrRk
        krrrrrrrrrrrrrRk
        .krrrrrrrrrrrRk.
        ..krrrrrrrrrRk..
        ...krrrrrrrRk...
        ....krrrrrRk....
        .....krrrRk.....
        ......krRk......
        .......kk.......
        ................
        """,
    ),

    /** History. */
    HISTORY(
        """
        .....kkkkkk.....
        ...kkvvvvvvkk...
        ..kvvwwwwwwvvk..
        .kvwwwwkwwwwwvk.
        .kvwwwwkwwwwwvk.
        kvwwwwwkwwwwwwVk
        kvwwwwwkwwwwwwVk
        kvwwwwwkwwwwwwVk
        kvwwwwwkkkkwwwVk
        kvwwwwwwwwwwwwVk
        kvwwwwwwwwwwwwVk
        .kvwwwwwwwwwwVk.
        .kvwwwwwwwwwwVk.
        ..kVVwwwwwwVVk..
        ...kkVVVVVVkk...
        .....kkkkkk.....
        """,
    ),

    /** Settings. */
    SETTINGS(
        """
        ......kkkk......
        ...kkksssskkk...
        ..kssksssskssk..
        .kssssssssssssk.
        .kssssssssssSSk.
        .kksssssssssskk.
        ksssssbbbbsssssk
        kssssbccbBbssSSk
        kssssbcbbBbssSSk
        kssssSbBBbSsSSSk
        .kksssSSSSsSSkk.
        .ksssssssssSSSk.
        .kssssssssSSSSk.
        ..kSSkSSSSkSSk..
        ...kkkSSSSkkk...
        ......kkkk......
        """,
    ),

    /** Register a plant. */
    ADD(
        """
        ................
        ......kkkk......
        .....kggggk.....
        .....klgggk.....
        .....klgggk.....
        ..kkkklgggkkkk..
        .kggggggggggggk.
        .kllgggggggggGk.
        .kggggggggggGGk.
        .kGGGGggggGGGGk.
        ..kkkkgggGkkkk..
        .....kgggGk.....
        .....kgggGk.....
        .....kGGGGk.....
        ......kkkk......
        ................
        """,
    ),

    /** The species dictionary. */
    DICTIONARY(
        """
        ..kkkkkkkkkkkk..
        .kBBBBBBBBBBBBk.
        .kBbbbbbbbbbbBk.
        .kBbbbbllbbbbBk.
        .kBbbllggllbbBk.
        .kBbblggggGbbBk.
        .kBbbbggGGbbbBk.
        .kBbbbbGGbbbbBk.
        .kBbbbbbbbbbbBk.
        .kBbyyyyyyyybBk.
        .kBbbbbbbbbbbBk.
        .kBwwwwwwwwwwwk.
        .kBsssssssssssk.
        .kBBBBBBBBBBBBk.
        ..kkkkkkkkkkkk..
        ................
        """,
    ),

    /** A plant kept indoors. */
    INDOOR(
        """
        .......kk.......
        ......krrk......
        .....krrrrk.....
        ....krrrrrrk....
        ...krrrrrrrrk...
        ..krrrrrrrrrrk..
        .krrrrrrrrrrrRk.
        kRRReeeeeeeeRRRk
        .kkeebbeenneekk.
        ..keebbeenneek..
        ..keeeeeenneek..
        ..keeeeeeyneYk..
        ..keeeeeenneYk..
        ..kYYYYYYNNYYk..
        ...kkkkkkkkkk...
        ................
        """,
    ),

    /** A plant at the farm. */
    FARM(
        """
        ........k.......
        .......klk......
        ...k...klk..k...
        ..klk..kglkklk..
        ..kglk.kglklgk..
        ..kggkklggkggk..
        ...kglkgggkgGk..
        .k.kggkgggGgGkk.
        klkkggGggGggGklk
        kglkkgggggggGlgk
        .kggggggggggGgk.
        .kkgGgggGggGGkk.
        knnnnnnnnnnnnnnk
        kNNNNnNNNNnNNNNk
        .kkkkkkkkkkkkkk.
        ................
        """,
    ),

    /** Done, e.g. watered. */
    CHECK(
        """
        ................
        .............k..
        ............kgk.
        ...........kgggk
        ..........kgggGk
        ..k......kgggGk.
        .kgk....kgggGk..
        kgggk..kgggGk...
        klgggkkgggGk....
        .klggggggGk.....
        ..klggggGk......
        ...klggGk.......
        ....kgGk........
        .....kk.........
        ................
        ................
        """,
    ),

    /** Sale type: basic, at the card's price. */
    BASIC(
        """
        .....kkkkkk.....
        ...kkyyyyyykk...
        ..kyyyyyyyyyyk..
        .kyyeeyyyyyyyyk.
        .kyeyyyyyyyyyYk.
        kyyyyyYYYYyyyyYk
        kyeyyyYyyyYyyyYk
        kyyyyyYyyyYyyyYk
        kyyyyyYYYYyyyyYk
        kyyyyyYyyYyyyyYk
        kyyyyyYyyyYyyYYk
        .kyyyyyyyyyyyYk.
        .kyyyyyyyyyyYYk.
        ..kYYyyyyyyYYk..
        ...kkYYYYYYkk...
        .....kkkkkk.....
        """,
    ),

    /** Sale type: a seasonal sale. */
    SEASONAL(
        """
        ...kkk....kkk...
        ..kyyyk..kyyyk..
        .kyykyykkyykyyk.
        .kyykkyyyykkyyk.
        .kkyyyyyyyyyykk.
        kpppppyyyypppppk
        kpppppyyyypppPPk
        kPPPPPYYYYPPPPPk
        .kppppyyyypppPk.
        .kppppyyyypppPk.
        .kppppyyyypppPk.
        .kppppyyyypppPk.
        .kppppyyyypppPk.
        .kPPPPYYYYPPPPk.
        ..kkkkkkkkkkkk..
        ................
        """,
    ),

    /** Sale type: a flash deal. */
    FLASH(
        """
        .......kkkkkk...
        ......kyyyyyyk..
        .....keyyyyyk...
        .....keyyyyk....
        ....keyyyyk.....
        ....keyyykkkk...
        ...keyyyyyyyyk..
        ...keyyyyyyyk...
        ..kyyyyyyyyk....
        ...kkkyyyyk.....
        .....kyyyk......
        ....koook.......
        ....kook........
        ...kook.........
        ...kok..........
        ....k...........
        """,
    ),

    /** Sale type: an auction. */
    AUCTION(
        """
        ......kk........
        .....knnk.......
        ....knnnnk......
        ...kntnnnnk.....
        ..kntnnnnnnk....
        .knnnnnnnnnnk...
        .knnnnnnnnNk....
        ..knnnnnnNnnk...
        ...knnnnNknnnk..
        ....knnNk.knnnk.
        .....kNk...knnnk
        ......k.....knnk
        .kkkkkkkk....kk.
        kyyyyyyyyk......
        kYYYYYYYYk......
        .kkkkkkkk.......
        """,
    ),
    ;

    val rows: List<String> = art.trimIndent().lines()

    /** What to paint: each row's neighbouring pixels of one colour, joined. */
    val runs: List<PixelRun> by lazy {
        rows.flatMapIndexed { y, row ->
            buildList {
                var x = 0
                while (x < row.length) {
                    val start = x
                    while (x < row.length && row[x] == row[start]) x++
                    PALETTE[row[start]]?.let { add(PixelRun(start, y, x - start, it)) }
                }
            }
        }
    }

    companion object {
        const val SIZE = 16
        const val CLEAR = '.'

        val PALETTE: Map<Char, Long> = mapOf(
            'k' to 0xFF2A2226,
            'w' to 0xFFFFFFFF,
            'r' to 0xFFE5484D,
            'R' to 0xFFB0303A,
            'o' to 0xFFF5872F,
            'y' to 0xFFFFD23F,
            'Y' to 0xFFE0A020,
            'g' to 0xFF5DB35A,
            'G' to 0xFF2F7D4A,
            'l' to 0xFFA5DC86,
            'b' to 0xFF4AA8F0,
            'B' to 0xFF2A6FC0,
            'c' to 0xFFBFE8FF,
            'p' to 0xFFF48FB1,
            'P' to 0xFFC95C86,
            'n' to 0xFF9A6240,
            'N' to 0xFF6B4029,
            's' to 0xFFD5D9DE,
            'S' to 0xFF8A9099,
            'v' to 0xFF9B6BE0,
            'V' to 0xFF6A45B0,
            't' to 0xFFE07B45,
            'T' to 0xFFB3532B,
            'e' to 0xFFF6E7C8,
        )
    }
}
