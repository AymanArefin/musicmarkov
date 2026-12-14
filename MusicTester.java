import java.util.List;
import java.util.ArrayList;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Scanner;
import java.io.File;

public class MusicTester
{
    public static void main(String[] args)
    {
        MusicMarkovChainGen2 chain = new MusicMarkovChainGen2();
        chain.train("nottingham-dataset/MIDI");

        File[] midiFiles = new File("nottingham-dataset/MIDI").listFiles();
        Scanner in = new Scanner(System.in);
        int score = 0;
        int round = 0;
        int noteLimit = 10;

        System.out.println("Guess if the melody is from the Nottingham dataset or the Markov chain.");
        System.out.println("Type \"n\" for Nottingham, \"m\" for Markov, or \"exit\" to quit.");
        System.out.print("How many notes per melody? ");
		noteLimit = in.nextInt();

        while (true)
        {
            boolean isReal = Math.random() > 0.5;
            List<String> notes = new ArrayList<String>();

            if (isReal)
            {
                File randomFile = midiFiles[(int)(Math.random() * midiFiles.length)];
                List<String> parsed = MidiParser.parse(randomFile.getPath());
                for (int i = 0; i < Math.min(noteLimit, parsed.size()); i++)
                    notes.add(parsed.get(i));
            }
            else
            {
                List<String> generated = chain.generateNotes();
                for (int i = 0; i < Math.min(noteLimit, generated.size()); i++)
                    notes.add(generated.get(i));
            }

            MidiWriter.write(notes, "output.mid");
            Queue<String> noteQueue = new LinkedList<String>(notes);
            MidiPlayer.play("output.mid", noteQueue);

            System.out.print("Nottingham or Markov? (n/m/exit): ");
            String input = in.next();

            if (input.equals("exit"))
                break;

            round++;
            boolean guessedReal = input.equals("n");

            if (guessedReal == isReal)
            {
                score++;
                System.out.println("Correct! It was " + (isReal ? "Nottingham." : "Markov."));
            }
            else
            {
                System.out.println("Wrong! It was " + (isReal ? "Nottingham." : "Markov."));
            }

            System.out.println("Score: " + score + "/" + round);
            System.out.println();
        }

        System.out.println("Final score: " + score + "/" + round);
    }
}
