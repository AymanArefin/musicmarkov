import java.util.List;
import java.util.ArrayList;
import java.io.File;
import java.io.FileWriter;
import java.util.Scanner;

/*
 * A 2nd order Markov chain that generates melodies from MIDI training data.
 * Extends MarkovChainGen2 so it uses both the last note and the note before that
 * to decide what note comes next, which produces more musical results than 1st order.
 * Automatically saves the trained graphs to markov_save.txt so it only trains once.
 */
public class MusicMarkovChainGen2 extends MarkovChainGen2
{
	public MusicMarkovChainGen2()
	{
		super();
	}

	/*
	 * Checks if markov_save.txt already exists.
	 * If it does -> loads the graphs from that file instead of retraining.
	 * If it does not -> trains on all the MIDI files and then saves to markov_save.txt.
	 */
	public void train(String folderName)
	{
		if (new File("markov_save.txt").exists())
		{
			System.out.println("Loading from markov_save.txt...");
			load("markov_save.txt");
		}
		else
		{
			trainFolder(new File(folderName));
			System.out.println("Saving to markov_save.txt...");
			save("markov_save.txt");
		}
	}

	/*
	 * Loops through all the files in a folder.
	 * If a file is a directory, it searches inside it too.
	 * If it is a .mid or .midi file, it trains on that file.
	 */
	private void trainFolder(File folder)
	{
		File[] files = folder.listFiles();
		if (files == null)
			return;
		for (File file : files)
		{
			if (file.isDirectory())
				trainFolder(file);
			else if (file.getName().endsWith(".mid") || file.getName().endsWith(".midi"))
				trainOnMidi(file);
		}
	}

	/*
	 * Parses one MIDI file into a list of notes and adds them to both graphs.
	 * The 1st order graph connects each note to the next note.
	 * The 2nd order graph connects each pair of consecutive notes to the note after them.
	 * addSentenceEnd() adds a connection from the last note to [END] so generation can stop.
	 */
	private void trainOnMidi(File file)
	{
		List<String> notes = MidiParser.parse(file.getPath());

		String prev = null;
		String prevPrev = null;

		for (String note : notes)
		{
			wg.addWord(note);

			if (prevPrev != null && prev != null)
			{
				String pair = prevPrev + " " + prev;
				wgPairs.add(pair);
				wgPairs.add(note);
				wgPairs.addEdge(pair, note);
				wgPairs.setWeight(pair, note, wgPairs.getWeight(pair, note) + 1);
			}

			prevPrev = prev;
			prev = note;
		}

		wg.addSentenceEnd();
	}

	/*
	 * Writes all the graph edges to a text file.
	 * Each line is [fromNode TAB toNode TAB weight].
	 * The WG section stores the 1st order graph.
	 * PAIRS stores the 2nd order graph.
	 */
	private void save(String filename)
	{
		try
		{
			FileWriter fw = new FileWriter(filename);

			fw.write("WG\n");
			for (String node : wg.getGraph().getNodes())
				for (String neighbor : wg.getGraph().getNeighbors(node))
					fw.write(node + "\t" + neighbor + "\t" + wg.getGraph().getWeight(node, neighbor) + "\n");

			fw.write("PAIRS\n");
			for (String node : wgPairs.getNodes())
				for (String neighbor : wgPairs.getNeighbors(node))
					fw.write(node + "\t" + neighbor + "\t" + wgPairs.getWeight(node, neighbor) + "\n");

			fw.write("END\n");
			fw.close();
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}

	/*
	 * Reads the save file and rebuilds the graphs from it.
	 * Uses the section headers WG and PAIRS to know which graph each line belongs to.
	 * Each line is split by tab to get the from node, to node, and weight.
	 */
	private void load(String filename)
	{
		try
		{
			Scanner in = new Scanner(new File(filename));
			String section = "";

			while (in.hasNextLine())
			{
				String line = in.nextLine();

				if (line.equals("WG") || line.equals("PAIRS") || line.equals("END"))
				{
					section = line;
					continue;
				}

				String[] parts = line.split("\t");
				String from = parts[0];
				String to = parts[1];
				int weight = Integer.parseInt(parts[2]);

				if (section.equals("WG"))
				{
					wg.getGraph().add(from);
					wg.getGraph().add(to);
					wg.getGraph().addEdge(from, to);
					wg.getGraph().setWeight(from, to, weight);
				}
				else if (section.equals("PAIRS"))
				{
					wgPairs.add(from);
					wgPairs.add(to);
					wgPairs.addEdge(from, to);
					wgPairs.setWeight(from, to, weight);
				}
			}

			in.close();
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}

	/*
	 * Generates a melody by picking notes one at a time using the Markov chain.
	 * Starts from [START] and stops when it reaches [END] or hits 200 notes.
	 * Returns the melody as a list of note name strings.
	 */
	public List<String> generateNotes()
	{
		lastWord = null;
		List<String> notes = new ArrayList<String>();
		String note = getNextWord();
		while (!note.equals("[END]") && notes.size() < 10)
		{
			notes.add(note);
			note = getNextWord();
		}
		return notes;
	}
}