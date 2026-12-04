// Generated from C:/CompilerProject/grammar/HTMLLexer.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenStream;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.misc.*;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class HTMLLexer extends Lexer {
	static { RuntimeMetaData.checkVersion("4.13.2", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		DOCTYPE=1, TAG_END_OPEN=2, TAG_OPEN=3, TEXT=4, TAG_NAME=5, TAG_NAME_WS=6, 
		TAG_SLASH=7, TAG_CLOSE=8, EQUALS=9, TH_ATTRIBUTE=10, ATTRIBUTE_NAME=11, 
		STRING=12, TAG_ATTR_WS=13;
	public static final int
		TAG_NAME_MODE=1, TAG_ATTR_MODE=2;
	public static String[] channelNames = {
		"DEFAULT_TOKEN_CHANNEL", "HIDDEN"
	};

	public static String[] modeNames = {
		"DEFAULT_MODE", "TAG_NAME_MODE", "TAG_ATTR_MODE"
	};

	private static String[] makeRuleNames() {
		return new String[] {
			"DOCTYPE", "TAG_END_OPEN", "TAG_OPEN", "TEXT", "TAG_NAME", "TAG_NAME_WS", 
			"TAG_SLASH", "TAG_CLOSE", "EQUALS", "TH_ATTRIBUTE", "ATTRIBUTE_NAME", 
			"STRING", "TAG_ATTR_WS"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, null, "'</'", "'<'", null, null, null, "'/'", "'>'", "'='"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, "DOCTYPE", "TAG_END_OPEN", "TAG_OPEN", "TEXT", "TAG_NAME", "TAG_NAME_WS", 
			"TAG_SLASH", "TAG_CLOSE", "EQUALS", "TH_ATTRIBUTE", "ATTRIBUTE_NAME", 
			"STRING", "TAG_ATTR_WS"
		};
	}
	private static final String[] _SYMBOLIC_NAMES = makeSymbolicNames();
	public static final Vocabulary VOCABULARY = new VocabularyImpl(_LITERAL_NAMES, _SYMBOLIC_NAMES);

	/**
	 * @deprecated Use {@link #VOCABULARY} instead.
	 */
	@Deprecated
	public static final String[] tokenNames;
	static {
		tokenNames = new String[_SYMBOLIC_NAMES.length];
		for (int i = 0; i < tokenNames.length; i++) {
			tokenNames[i] = VOCABULARY.getLiteralName(i);
			if (tokenNames[i] == null) {
				tokenNames[i] = VOCABULARY.getSymbolicName(i);
			}

			if (tokenNames[i] == null) {
				tokenNames[i] = "<INVALID>";
			}
		}
	}

	@Override
	@Deprecated
	public String[] getTokenNames() {
		return tokenNames;
	}

	@Override

	public Vocabulary getVocabulary() {
		return VOCABULARY;
	}


	public HTMLLexer(CharStream input) {
		super(input);
		_interp = new LexerATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@Override
	public String getGrammarFileName() { return "HTMLLexer.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public String[] getChannelNames() { return channelNames; }

	@Override
	public String[] getModeNames() { return modeNames; }

	@Override
	public ATN getATN() { return _ATN; }

	public static final String _serializedATN =
		"\u0004\u0000\r}\u0006\uffff\uffff\u0006\uffff\uffff\u0006\uffff\uffff"+
		"\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001\u0002\u0002\u0007\u0002"+
		"\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004\u0002\u0005\u0007\u0005"+
		"\u0002\u0006\u0007\u0006\u0002\u0007\u0007\u0007\u0002\b\u0007\b\u0002"+
		"\t\u0007\t\u0002\n\u0007\n\u0002\u000b\u0007\u000b\u0002\f\u0007\f\u0001"+
		"\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0005\u0000\"\b\u0000\n\u0000"+
		"\f\u0000%\t\u0000\u0001\u0000\u0001\u0000\u0001\u0001\u0001\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0002\u0001\u0002\u0001\u0002\u0001"+
		"\u0002\u0001\u0003\u0004\u00033\b\u0003\u000b\u0003\f\u00034\u0001\u0004"+
		"\u0001\u0004\u0005\u00049\b\u0004\n\u0004\f\u0004<\t\u0004\u0001\u0004"+
		"\u0001\u0004\u0001\u0005\u0004\u0005A\b\u0005\u000b\u0005\f\u0005B\u0001"+
		"\u0005\u0001\u0005\u0001\u0006\u0001\u0006\u0001\u0007\u0001\u0007\u0001"+
		"\u0007\u0001\u0007\u0001\b\u0001\b\u0001\t\u0001\t\u0001\t\u0001\t\u0001"+
		"\t\u0001\t\u0005\tU\b\t\n\t\f\tX\t\t\u0001\n\u0001\n\u0005\n\\\b\n\n\n"+
		"\f\n_\t\n\u0001\u000b\u0001\u000b\u0001\u000b\u0001\u000b\u0005\u000b"+
		"e\b\u000b\n\u000b\f\u000bh\t\u000b\u0001\u000b\u0001\u000b\u0001\u000b"+
		"\u0001\u000b\u0001\u000b\u0005\u000bo\b\u000b\n\u000b\f\u000br\t\u000b"+
		"\u0001\u000b\u0003\u000bu\b\u000b\u0001\f\u0004\fx\b\f\u000b\f\f\fy\u0001"+
		"\f\u0001\f\u0000\u0000\r\u0003\u0001\u0005\u0002\u0007\u0003\t\u0004\u000b"+
		"\u0005\r\u0006\u000f\u0007\u0011\b\u0013\t\u0015\n\u0017\u000b\u0019\f"+
		"\u001b\r\u0003\u0000\u0001\u0002\n\u0001\u0000>>\u0001\u0000<<\u0002\u0000"+
		"AZaz\u0004\u0000--09AZaz\u0003\u0000\t\n\r\r  \u0005\u0000--09AZ__az\u0004"+
		"\u0000::AZ__az\u0005\u0000-.0:AZ__az\u0002\u0000\"\"\\\\\u0002\u0000\'"+
		"\'\\\\\u0086\u0000\u0003\u0001\u0000\u0000\u0000\u0000\u0005\u0001\u0000"+
		"\u0000\u0000\u0000\u0007\u0001\u0000\u0000\u0000\u0000\t\u0001\u0000\u0000"+
		"\u0000\u0001\u000b\u0001\u0000\u0000\u0000\u0001\r\u0001\u0000\u0000\u0000"+
		"\u0002\u000f\u0001\u0000\u0000\u0000\u0002\u0011\u0001\u0000\u0000\u0000"+
		"\u0002\u0013\u0001\u0000\u0000\u0000\u0002\u0015\u0001\u0000\u0000\u0000"+
		"\u0002\u0017\u0001\u0000\u0000\u0000\u0002\u0019\u0001\u0000\u0000\u0000"+
		"\u0002\u001b\u0001\u0000\u0000\u0000\u0003\u001d\u0001\u0000\u0000\u0000"+
		"\u0005(\u0001\u0000\u0000\u0000\u0007-\u0001\u0000\u0000\u0000\t2\u0001"+
		"\u0000\u0000\u0000\u000b6\u0001\u0000\u0000\u0000\r@\u0001\u0000\u0000"+
		"\u0000\u000fF\u0001\u0000\u0000\u0000\u0011H\u0001\u0000\u0000\u0000\u0013"+
		"L\u0001\u0000\u0000\u0000\u0015N\u0001\u0000\u0000\u0000\u0017Y\u0001"+
		"\u0000\u0000\u0000\u0019t\u0001\u0000\u0000\u0000\u001bw\u0001\u0000\u0000"+
		"\u0000\u001d\u001e\u0005<\u0000\u0000\u001e\u001f\u0005!\u0000\u0000\u001f"+
		"#\u0001\u0000\u0000\u0000 \"\b\u0000\u0000\u0000! \u0001\u0000\u0000\u0000"+
		"\"%\u0001\u0000\u0000\u0000#!\u0001\u0000\u0000\u0000#$\u0001\u0000\u0000"+
		"\u0000$&\u0001\u0000\u0000\u0000%#\u0001\u0000\u0000\u0000&\'\u0005>\u0000"+
		"\u0000\'\u0004\u0001\u0000\u0000\u0000()\u0005<\u0000\u0000)*\u0005/\u0000"+
		"\u0000*+\u0001\u0000\u0000\u0000+,\u0006\u0001\u0000\u0000,\u0006\u0001"+
		"\u0000\u0000\u0000-.\u0005<\u0000\u0000./\u0001\u0000\u0000\u0000/0\u0006"+
		"\u0002\u0000\u00000\b\u0001\u0000\u0000\u000013\b\u0001\u0000\u000021"+
		"\u0001\u0000\u0000\u000034\u0001\u0000\u0000\u000042\u0001\u0000\u0000"+
		"\u000045\u0001\u0000\u0000\u00005\n\u0001\u0000\u0000\u00006:\u0007\u0002"+
		"\u0000\u000079\u0007\u0003\u0000\u000087\u0001\u0000\u0000\u00009<\u0001"+
		"\u0000\u0000\u0000:8\u0001\u0000\u0000\u0000:;\u0001\u0000\u0000\u0000"+
		";=\u0001\u0000\u0000\u0000<:\u0001\u0000\u0000\u0000=>\u0006\u0004\u0001"+
		"\u0000>\f\u0001\u0000\u0000\u0000?A\u0007\u0004\u0000\u0000@?\u0001\u0000"+
		"\u0000\u0000AB\u0001\u0000\u0000\u0000B@\u0001\u0000\u0000\u0000BC\u0001"+
		"\u0000\u0000\u0000CD\u0001\u0000\u0000\u0000DE\u0006\u0005\u0002\u0000"+
		"E\u000e\u0001\u0000\u0000\u0000FG\u0005/\u0000\u0000G\u0010\u0001\u0000"+
		"\u0000\u0000HI\u0005>\u0000\u0000IJ\u0001\u0000\u0000\u0000JK\u0006\u0007"+
		"\u0003\u0000K\u0012\u0001\u0000\u0000\u0000LM\u0005=\u0000\u0000M\u0014"+
		"\u0001\u0000\u0000\u0000NO\u0005t\u0000\u0000OP\u0005h\u0000\u0000PQ\u0005"+
		":\u0000\u0000QR\u0001\u0000\u0000\u0000RV\u0007\u0002\u0000\u0000SU\u0007"+
		"\u0005\u0000\u0000TS\u0001\u0000\u0000\u0000UX\u0001\u0000\u0000\u0000"+
		"VT\u0001\u0000\u0000\u0000VW\u0001\u0000\u0000\u0000W\u0016\u0001\u0000"+
		"\u0000\u0000XV\u0001\u0000\u0000\u0000Y]\u0007\u0006\u0000\u0000Z\\\u0007"+
		"\u0007\u0000\u0000[Z\u0001\u0000\u0000\u0000\\_\u0001\u0000\u0000\u0000"+
		"][\u0001\u0000\u0000\u0000]^\u0001\u0000\u0000\u0000^\u0018\u0001\u0000"+
		"\u0000\u0000_]\u0001\u0000\u0000\u0000`f\u0005\"\u0000\u0000ab\u0005\\"+
		"\u0000\u0000be\t\u0000\u0000\u0000ce\b\b\u0000\u0000da\u0001\u0000\u0000"+
		"\u0000dc\u0001\u0000\u0000\u0000eh\u0001\u0000\u0000\u0000fd\u0001\u0000"+
		"\u0000\u0000fg\u0001\u0000\u0000\u0000gi\u0001\u0000\u0000\u0000hf\u0001"+
		"\u0000\u0000\u0000iu\u0005\"\u0000\u0000jp\u0005\'\u0000\u0000kl\u0005"+
		"\\\u0000\u0000lo\t\u0000\u0000\u0000mo\b\t\u0000\u0000nk\u0001\u0000\u0000"+
		"\u0000nm\u0001\u0000\u0000\u0000or\u0001\u0000\u0000\u0000pn\u0001\u0000"+
		"\u0000\u0000pq\u0001\u0000\u0000\u0000qs\u0001\u0000\u0000\u0000rp\u0001"+
		"\u0000\u0000\u0000su\u0005\'\u0000\u0000t`\u0001\u0000\u0000\u0000tj\u0001"+
		"\u0000\u0000\u0000u\u001a\u0001\u0000\u0000\u0000vx\u0007\u0004\u0000"+
		"\u0000wv\u0001\u0000\u0000\u0000xy\u0001\u0000\u0000\u0000yw\u0001\u0000"+
		"\u0000\u0000yz\u0001\u0000\u0000\u0000z{\u0001\u0000\u0000\u0000{|\u0006"+
		"\f\u0002\u0000|\u001c\u0001\u0000\u0000\u0000\u000f\u0000\u0001\u0002"+
		"#4:BV]dfnpty\u0004\u0005\u0001\u0000\u0002\u0002\u0000\u0006\u0000\u0000"+
		"\u0004\u0000\u0000";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}