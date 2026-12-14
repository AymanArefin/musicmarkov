import javax.sound.midi.*;
import java.io.File;
import java.util.List;

/*
 * Writes a list of note name strings to a MIDI file.
 * Each note is written as a quarter note at 480 ticks.
 */
public class MidiWriter
{
	/*
	 * Goes through each note in the list and creates a NOTE_ON and NOTE_OFF event for it.
	 * NOTE_ON starts the note and NOTE_OFF ends it exactly one beat later.
	 * Rest notes just add time without any sound.
	 * Saves the result as a type 0 MIDI file.
	 */
	public static void write(List<String> notes, String filename)
	{
		try
		{
			Sequence seq = new Sequence(Sequence.PPQ, 480);
			Track track = seq.createTrack();

			int tick = 0;
			int noteDuration = 480;

			for (String note : notes)
			{
				if (note.equals("REST"))
				{
					tick += noteDuration;
					continue;
				}

				int midiNote = NoteState.toMidiNote(note);

				ShortMessage noteOn = new ShortMessage();
				noteOn.setMessage(ShortMessage.NOTE_ON, 0, midiNote, 64);
				track.add(new MidiEvent(noteOn, tick));

				ShortMessage noteOff = new ShortMessage();
				noteOff.setMessage(ShortMessage.NOTE_OFF, 0, midiNote, 0);
				track.add(new MidiEvent(noteOff, tick + noteDuration));

				tick += noteDuration;
			}

			MidiSystem.write(seq, 0, new File(filename));
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
}
