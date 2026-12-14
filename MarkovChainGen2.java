import java.util.List;
import java.util.LinkedList;
import java.util.Map;
import java.util.HashMap;
import java.io.File;
import java.util.Scanner;

public class MarkovChainGen2 extends MarkovChain
{
	protected WeightedAdjacencyListGraph<String> wgPairs;
	protected String gen2LastWord;
	protected String gen2LastLastWord;

	public MarkovChainGen2()
	{
		super();
		wgPairs = new WeightedAdjacencyListGraph<String>();
		gen2LastWord = null;
		gen2LastLastWord = null;
	}

	@Override
	public void train(String filename)
	{
		super.train(filename);

		try
		{
			File file = new File(filename);
			Scanner in = new Scanner(file);
			String prevPrev = null;
			String prev = null;
			while (in.hasNextLine())
			{
				String[] words = in.nextLine().split(" ");
				for (String word : words)
				{
					word = word.trim();
					if (word.equals(""))
						continue;
					if (prevPrev != null && prev != null)
					{
						String pair = prevPrev + " " + prev;
						wgPairs.add(pair);
						wgPairs.add(word);
						wgPairs.addEdge(pair, word);
						wgPairs.setWeight(pair, word, wgPairs.getWeight(pair, word) + 1);
					}
					prevPrev = prev;
					prev = word;
				}
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}

	@Override
	public List<String> getNextWords()
	{
		List<String> words = super.getNextWords();

		if (gen2LastLastWord != null && gen2LastWord != null)
		{
			String pair = gen2LastLastWord + " " + gen2LastWord;
			Map<String, Integer> pairWeights = wgPairs.getNeighborWeights(pair);
			for (String neighbor : pairWeights.keySet())
			{
				int weight = pairWeights.get(neighbor);
				for (int i = 0; i < weight; i++)
					words.add(neighbor);
			}
		}

		return words;
	}

	@Override
	public String getNextWord()
	{
		String word = super.getNextWord();

		if (word.equals("[END]"))
		{
			gen2LastWord = null;
			gen2LastLastWord = null;
		}
		else
		{
			gen2LastLastWord = gen2LastWord;
			gen2LastWord = word;
		}

		return word;
	}
}
