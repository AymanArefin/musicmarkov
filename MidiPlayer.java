import javax.sound.midi.*;
import java.io.File;
import java.util.Queue;

/*
 * Plays a MIDI file.
 * Uses javax.sound.midi.
 */
public class MidiPlayer
{
	/*
	 * Plays the MIDI file and pops one note from the queue every 500ms to print it.
	 * 500ms matches one quarter note at 120 BPM so the printed notes line up with the music.
	 * Closes the sequencer when done so it does not keep running in the background.
	 */
	public static void play(String filename, Queue<String> notes)
	{
		try
		{
			Sequencer sequencer = MidiSystem.getSequencer();
			sequencer.open();
			sequencer.setSequence(MidiSystem.getSequence(new File(filename)));
			sequencer.start();

			while (sequencer.isRunning())
			{
				if (!notes.isEmpty())
					System.out.println("Playing: " + notes.poll());
				Thread.sleep(500);
			}

			sequencer.stop();
			sequencer.close();
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
}
