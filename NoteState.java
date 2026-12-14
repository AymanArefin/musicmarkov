/*
 * Converts between MIDI note numbers (0-127) and note name strings.
 * Sharp notes are written with a #.
 */
public class NoteState
{
	private static String[] NOTE_NAMES = {"C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"};

	/*
	 * Takes a MIDI note number and returns a note name string.
	 * The note name is found using mod 12 and theoctave is found by dividing by 12.
	 */
	public static String toNoteName(int midiNote)
	{
		String name = NOTE_NAMES[midiNote % 12];
		int octave = (midiNote / 12) - 1;
		return name + octave;
	}

	/*
	 * Takes a note name string and returns the MIDI note number.
	 * Checks if the second character is '#' to handle sharp notes like "C#4".
	 */
	public static int toMidiNote(String noteName)
	{
		if (noteName.equals("REST"))
			return -1;

		int octaveStart = 1;
		if (noteName.length() > 1 && noteName.charAt(1) == '#')
			octaveStart = 2;

		String notePart = noteName.substring(0, octaveStart);
		int noteIndex = 0;
		for (int i = 0; i < NOTE_NAMES.length; i++)
		{
			if (NOTE_NAMES[i].equals(notePart))
			{
				noteIndex = i;
				break;
			}
		}

		int octave = Integer.parseInt(noteName.substring(octaveStart));
		return (octave + 1) * 12 + noteIndex;
	}
}
