import java.util.List;
import java.util.LinkedList;
import java.util.Map;

public class MarkovChain
{
	protected WordGraph wg;
	protected String lastWord;

	public MarkovChain()
	{
		wg = new WordGraph();
		lastWord = null;
	}

	public void train(String filename)
	{
		wg.processFile(filename);
	}

	public List<String> getNextWords()
	{
		String current = lastWord;
		if (current == null)
			current = "[START]";

		List<String> result = new LinkedList<String>();
		Map<String, Integer> neighborWeights = wg.getGraph().getNeighborWeights(current);
		for (String neighbor : neighborWeights.keySet())
		{
			int weight = neighborWeights.get(neighbor);
			for (int i = 0; i < weight; i++)
				result.add(neighbor);
		}
		return result;
	}

	public String getNextWord()
	{
		if (lastWord != null && lastWord.equals("[END]"))
			lastWord = null;

		List<String> words = getNextWords();
		if (words.size() == 0)
		{
			lastWord = "[END]";
			return "[END]";
		}

		int index = (int)(Math.random() * words.size());
		lastWord = words.get(index);
		return lastWord;
	}

	public String generateSentence()
	{
		lastWord = null;
		String sentence = "";
		String word = getNextWord();
		while (!word.equals("[END]"))
		{
			if (!sentence.equals(""))
				sentence = sentence + " ";
			sentence = sentence + word;
			word = getNextWord();
		}
		return sentence;
	}
}
