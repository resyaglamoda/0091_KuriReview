const { pool } = require("../config/database");

const genreNames = [
  "Action", "Adventure", "Fantasy", "Romance", "Comedy",
  "Drama", "Sci-Fi", "Mystery", "Horror", "Slice of Life",
  "Sports", "Supernatural", "Thriller", "Mecha", "Historical"
];

// Format: judul | genre utama | studio | tahun
// Studio kosong berarti belum ditentukan.
const catalog = `
Fullmetal Alchemist: Brotherhood|Adventure|Bones|2009
Death Note|Thriller|Madhouse|2006
Attack on Titan|Action|Wit Studio|2013
Demon Slayer|Action|Ufotable|2019
Jujutsu Kaisen|Supernatural|MAPPA|2020
One Punch Man|Comedy|Madhouse|2015
Hunter x Hunter|Adventure|Madhouse|2011
Naruto|Action|Pierrot|2002
Naruto Shippuden|Action|Pierrot|2007
Bleach|Supernatural|Pierrot|2004
One Piece|Adventure|Toei Animation|1999
Tokyo Ghoul|Horror|Pierrot|2014
Sword Art Online|Fantasy|A-1 Pictures|2012
No Game No Life|Fantasy|Madhouse|2014
Steins;Gate|Sci-Fi|White Fox|2011
Re:Zero|Fantasy|White Fox|2016
Fate/Zero|Fantasy|Ufotable|2011
Fate/stay night: Unlimited Blade Works|Fantasy|Ufotable|2014
My Hero Academia|Action|Bones|2016
Mob Psycho 100|Supernatural|Bones|2016
Spy x Family|Comedy|Wit Studio|2022
Chainsaw Man|Action|MAPPA|2022
Vinland Saga|Historical|Wit Studio|2019
Frieren: Beyond Journey's End|Fantasy|Madhouse|2023
Solo Leveling|Action|A-1 Pictures|2024
Bocchi the Rock!|Comedy|CloverWorks|2022
Horimiya|Romance|CloverWorks|2021
Kaguya-sama: Love Is War|Romance|A-1 Pictures|2019
Your Lie in April|Drama|A-1 Pictures|2014
Anohana|Drama|A-1 Pictures|2011
Violet Evergarden|Drama|Kyoto Animation|2018
Clannad|Drama|Kyoto Animation|2007
K-On!|Slice of Life|Kyoto Animation|2009
A Silent Voice|Drama|Kyoto Animation|2016
Haikyu!!|Sports|Production I.G|2014
Kuroko's Basketball|Sports|Production I.G|2012
Blue Lock|Sports||2022
Slam Dunk|Sports|Toei Animation|1993
Dr. Stone|Sci-Fi||2019
Code Geass|Mecha|Sunrise|2006
Mobile Suit Gundam 00|Mecha|Sunrise|2007
Gurren Lagann|Mecha||2007
Kill la Kill|Action|Trigger|2013
Cyberpunk: Edgerunners|Sci-Fi|Trigger|2022
JoJo's Bizarre Adventure|Adventure|David Production|2012
Fire Force|Action|David Production|2019
Fairy Tail|Fantasy|A-1 Pictures|2009
Black Clover|Fantasy|Pierrot|2017
The Promised Neverland|Mystery|CloverWorks|2019
Erased|Mystery|A-1 Pictures|2016
`.trim().split("\n").map(line => line.trim().split("|"));

(async () => {
  const client = await pool.connect();

  try {
    await client.query("BEGIN");

    // Menghindari bentrokan ID ketika seeder berjalan.
    await client.query(
      "LOCK TABLE genres, anime IN SHARE ROW EXCLUSIVE MODE"
    );

    const existingGenres = await client.query(
      "SELECT genre_id, name FROM genres"
    );

    const genreMap = new Map(
      existingGenres.rows.map(g => [
        g.name.toLowerCase(),
        String(g.genre_id)
      ])
    );

    const genreMax = await client.query(
      "SELECT COALESCE(MAX(genre_id), 0)::text AS id FROM genres"
    );

    let nextGenreId = BigInt(genreMax.rows[0].id);
    let addedGenres = 0;

    for (const name of genreNames) {
      const key = name.toLowerCase();

      if (genreMap.has(key)) continue;

      nextGenreId++;

      await client.query(
        `INSERT INTO genres (genre_id, name)
         VALUES ($1, $2)`,
        [nextGenreId.toString(), name]
      );

      genreMap.set(key, nextGenreId.toString());
      addedGenres++;
    }

    const studioRows = await client.query(
      "SELECT studio_id, name FROM studios"
    );

    const studioMap = new Map(
      studioRows.rows.map(s => [
        s.name.toLowerCase(),
        String(s.studio_id)
      ])
    );

    const animeRows = await client.query(
      "SELECT anime_id, title FROM anime"
    );

    const existingTitles = new Set(
      animeRows.rows.map(a => a.title.toLowerCase())
    );

    const animeMax = await client.query(
      "SELECT COALESCE(MAX(anime_id), 0)::text AS id FROM anime"
    );

    let nextAnimeId = BigInt(animeMax.rows[0].id);
    let addedAnime = 0;
    let skippedAnime = 0;

    for (const [title, genre, studio, year] of catalog) {
      const key = title.toLowerCase();

      if (existingTitles.has(key)) {
        skippedAnime++;
        continue;
      }

      const genreId = genreMap.get(genre.toLowerCase());

      if (!genreId) {
        throw new Error("Genre tidak ditemukan: " + genre);
      }

      const studioId = studio
        ? studioMap.get(studio.toLowerCase())
        : null;

      if (studio && !studioId) {
        throw new Error("Studio tidak ditemukan: " + studio);
      }

      nextAnimeId++;

      const status = title === "One Piece"
        ? "ONGOING"
        : "COMPLETED";

      await client.query(
        `INSERT INTO anime (
          anime_id,
          genre_id,
          studio_id,
          title,
          synopsis,
          season_year,
          airing_status,
          poster_path
        ) VALUES ($1, $2, $3, $4, $5, $6, $7, $8)`,
        [
          nextAnimeId.toString(),
          genreId,
          studioId || null,
          title,
          null,
          Number(year),
          status,
          null
        ]
      );

      existingTitles.add(key);
      addedAnime++;
      console.log("[INSERT] " + title);
    }

    await client.query("COMMIT");

    console.log("\n=== SEEDER BERHASIL ===");
    console.log("Genre ditambahkan:", addedGenres);
    console.log("Anime ditambahkan:", addedAnime);
    console.log("Anime dilewati:", skippedAnime);

  } catch (error) {
    await client.query("ROLLBACK");
    console.error("SEEDER GAGAL:", error.message);
    process.exitCode = 1;
  } finally {
    client.release();
    await pool.end();
  }
})();