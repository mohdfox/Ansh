import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.Scanner;
// test git

public class Main {
    static Scanner in = new Scanner(System.in);
    static Random random = new Random();
    static ArrayList<Artist> artists = new ArrayList<>();

    static class Artist {
        String name;
        int songs;   // how many of their songs are on your playlist
        int weight;  // how often you want to hear them
        int lastSong = 0;
        int plays = 0;
        ArrayList<Integer> unplayed = new ArrayList<>();

        Artist(String name, int songs, int weight) {
            this.name = name;
            this.songs = songs;
            this.weight = weight;
        }

        // Every song plays once before any of this artist's songs repeats
        int nextSong() {
            if (unplayed.isEmpty()) {
                for (int i = 1; i <= songs; i++) {
                    unplayed.add(i);
                }
                Collections.shuffle(unplayed, random);
                // don't start the new round with the song that just played
                if (songs > 1 && unplayed.get(0) == lastSong) {
                    Collections.swap(unplayed, 0, songs - 1);
                }
            }
            lastSong = unplayed.remove(0);
            plays++;
            return lastSong;
        }
    }

    public static void main(String[] args) {
        input();
        shuffle(readNumber("How many songs should I queue?"));
        results();
    }

    public static void input() { // asks for artist, # of songs and weight
        int count = readNumber("How many artists?");
        for (int i = 0; i < count; i++) {
            System.out.println("Artist?");
            String name = in.nextLine().trim();
            int songs = readNumber("How many " + name + " songs?");
            int weight = readNumber("Weight for " + name + "? (higher = more often)");
            artists.add(new Artist(name, songs, weight));
        }
    }

    // keeps asking until you type a whole number above 0
    public static int readNumber(String question) {
        while (true) {
            System.out.println(question);
            try {
                int number = Integer.parseInt(in.nextLine().trim());
                if (number > 0) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // not a number, so ask again
            }
            System.out.println("Please type a whole number above 0.");
        }
    }

    public static Artist pickArtist() { // weighted random pick
        int total = 0;
        for (Artist a : artists) {
            total += a.weight;
        }
        int ticket = random.nextInt(total);
        for (Artist a : artists) {
            ticket -= a.weight;
            if (ticket < 0) {
                return a;
            }
        }
        throw new IllegalStateException("No artist picked");
    }

    public static void shuffle(int length) {
        System.out.println("\n--- FairShuffle ---");
        for (int i = 1; i <= length; i++) {
            Artist a = pickArtist();
            System.out.println(i + ". " + a.name + " - song " + a.nextSong());
        }
    }

    public static void results() {
        int totalSongs = 0;
        int totalPlays = 0;
        for (Artist a : artists) {
            totalSongs += a.songs;
            totalPlays += a.plays;
        }
        System.out.println("\nArtist: normal shuffle -> this FairShuffle");
        for (Artist a : artists) {
            System.out.println(a.name + ": " + Math.round(100.0 * a.songs / totalSongs) + "% -> "
                    + Math.round(100.0 * a.plays / totalPlays) + "%");
        }
    }
}