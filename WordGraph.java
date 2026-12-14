import java.io.File;
import java.util.Scanner;

public class WordGraph
{
	private WeightedGraph<String> graph;
	private String lastWord;

	public WordGraph()
	{
		graph = new WeightedAdjacencyListGraph<String>();
		lastWord = null;
		graph.add("[START]");
		graph.add("[END]");
	}

	public boolean isEndWord(String word)
	{
		if (word.length() == 0)
			return false;
		char last = word.charAt(word.length() - 1);
		return last == '.' || last == '?' || last == '!' || last == '\'' || last == '"';
	}

	public void addWord(String newWord)
	{
		newWord = newWord.trim();
		if (newWord.equals(""))
			return;

		if (lastWord == null)
			lastWord = "[START]";

		graph.add(newWord);
		graph.addEdge(lastWord, newWord);
		graph.setWeight(lastWord, newWord, graph.getWeight(lastWord, newWord) + 1);
		lastWord = newWord;

		if (isEndWord(newWord))
		{
			graph.addEdge(newWord, "[END]");
			graph.setWeight(newWord, "[END]", graph.getWeight(newWord, "[END]") + 1);
			lastWord = null;
		}
	}

	public void processString(String str)
	{
		String[] words = str.split(" ");
		for (String word : words)
			addWord(word);
	}

	public void processFile(String filename)
	{
		try
		{
			File file = new File(filename);
			Scanner in = new Scanner(file);
			while (in.hasNextLine())
				processString(in.nextLine());
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}

	public void addSentenceEnd()
	{
		if (lastWord != null)
		{
			graph.addEdge(lastWord, "[END]");
			graph.setWeight(lastWord, "[END]", graph.getWeight(lastWord, "[END]") + 1);
			lastWord = null;
		}
	}

	public WeightedGraph<String> getGraph()
	{
		return graph;
	}

	public String toString()
	{
		return graph.toString();
	}
}
