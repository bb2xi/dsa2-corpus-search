OpenNLP model files go here.

Download these three files and place them in this folder:

  en-sent.bin        https://opennlp.sourceforge.net/models-1.5/en-sent.bin
  en-token.bin       https://opennlp.sourceforge.net/models-1.5/en-token.bin
  en-pos-maxent.bin  https://opennlp.sourceforge.net/models-1.5/en-pos-maxent.bin

Without these files the app still works but uses basic rule-based fallbacks
(simple suffix splitting for lemmas, rough POS guessing).
