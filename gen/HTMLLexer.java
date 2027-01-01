// Generated from grammar/HTMLLexer.g4 by ANTLR 4.13.2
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
		HTML_COMMENT=1, DOCTYPE=2, TAG_END_OPEN=3, TAG_OPEN=4, TEXT=5, TAG_NAME=6, 
		TAG_NAME_WS=7, TAG_SLASH=8, TAG_CLOSE=9, EQUALS=10, TH_ATTRIBUTE=11, ATTRIBUTE_NAME=12, 
		STRING=13, TAG_ATTR_WS=14;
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
			"HTML_COMMENT", "DOCTYPE", "TAG_END_OPEN", "TAG_OPEN", "TEXT", "TAG_NAME", 
			"TAG_NAME_WS", "TAG_SLASH", "TAG_CLOSE", "EQUALS", "TH_ATTRIBUTE", "ATTRIBUTE_NAME", 
			"STRING", "TAG_ATTR_WS"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, null, null, "'</'", "'<'", null, null, null, "'/'", "'>'", "'='"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, "HTML_COMMENT", "DOCTYPE", "TAG_END_OPEN", "TAG_OPEN", "TEXT", 
			"TAG_NAME", "TAG_NAME_WS", "TAG_SLASH", "TAG_CLOSE", "EQUALS", "TH_ATTRIBUTE", 
			"ATTRIBUTE_NAME", "STRING", "TAG_ATTR_WS"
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
		"\u0004\u0000\u000e\u0097\u0006\uffff\uffff\u0006\uffff\uffff\u0006\uffff"+
		"\uffff\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001\u0002\u0002\u0007"+
		"\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004\u0002\u0005\u0007"+
		"\u0005\u0002\u0006\u0007\u0006\u0002\u0007\u0007\u0007\u0002\b\u0007\b"+
		"\u0002\t\u0007\t\u0002\n\u0007\n\u0002\u000b\u0007\u000b\u0002\f\u0007"+
		"\f\u0002\r\u0007\r\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0001"+
		"\u0000\u0001\u0000\u0005\u0000&\b\u0000\n\u0000\f\u0000)\t\u0000\u0001"+
		"\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0005\u0001<\b"+
		"\u0001\n\u0001\f\u0001?\t\u0001\u0001\u0001\u0001\u0001\u0001\u0002\u0001"+
		"\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0003\u0001\u0003\u0001"+
		"\u0003\u0001\u0003\u0001\u0004\u0004\u0004M\b\u0004\u000b\u0004\f\u0004"+
		"N\u0001\u0005\u0001\u0005\u0005\u0005S\b\u0005\n\u0005\f\u0005V\t\u0005"+
		"\u0001\u0005\u0001\u0005\u0001\u0006\u0004\u0006[\b\u0006\u000b\u0006"+
		"\f\u0006\\\u0001\u0006\u0001\u0006\u0001\u0007\u0001\u0007\u0001\b\u0001"+
		"\b\u0001\b\u0001\b\u0001\t\u0001\t\u0001\n\u0001\n\u0001\n\u0001\n\u0001"+
		"\n\u0001\n\u0005\no\b\n\n\n\f\nr\t\n\u0001\u000b\u0001\u000b\u0005\u000b"+
		"v\b\u000b\n\u000b\f\u000by\t\u000b\u0001\f\u0001\f\u0001\f\u0001\f\u0005"+
		"\f\u007f\b\f\n\f\f\f\u0082\t\f\u0001\f\u0001\f\u0001\f\u0001\f\u0001\f"+
		"\u0005\f\u0089\b\f\n\f\f\f\u008c\t\f\u0001\f\u0003\f\u008f\b\f\u0001\r"+
		"\u0004\r\u0092\b\r\u000b\r\f\r\u0093\u0001\r\u0001\r\u0001\'\u0000\u000e"+
		"\u0003\u0001\u0005\u0002\u0007\u0003\t\u0004\u000b\u0005\r\u0006\u000f"+
		"\u0007\u0011\b\u0013\t\u0015\n\u0017\u000b\u0019\f\u001b\r\u001d\u000e"+
		"\u0003\u0000\u0001\u0002\u0011\u0002\u0000DDdd\u0002\u0000OOoo\u0002\u0000"+
		"CCcc\u0002\u0000TTtt\u0002\u0000YYyy\u0002\u0000PPpp\u0002\u0000EEee\u0001"+
		"\u0000>>\u0001\u0000<<\u0002\u0000AZaz\u0004\u0000--09AZaz\u0003\u0000"+
		"\t\n\r\r  \u0005\u0000--09AZ__az\u0004\u0000::AZ__az\u0005\u0000-.0:A"+
		"Z__az\u0002\u0000\"\"\\\\\u0002\u0000\'\'\\\\\u00a1\u0000\u0003\u0001"+
		"\u0000\u0000\u0000\u0000\u0005\u0001\u0000\u0000\u0000\u0000\u0007\u0001"+
		"\u0000\u0000\u0000\u0000\t\u0001\u0000\u0000\u0000\u0000\u000b\u0001\u0000"+
		"\u0000\u0000\u0001\r\u0001\u0000\u0000\u0000\u0001\u000f\u0001\u0000\u0000"+
		"\u0000\u0002\u0011\u0001\u0000\u0000\u0000\u0002\u0013\u0001\u0000\u0000"+
		"\u0000\u0002\u0015\u0001\u0000\u0000\u0000\u0002\u0017\u0001\u0000\u0000"+
		"\u0000\u0002\u0019\u0001\u0000\u0000\u0000\u0002\u001b\u0001\u0000\u0000"+
		"\u0000\u0002\u001d\u0001\u0000\u0000\u0000\u0003\u001f\u0001\u0000\u0000"+
		"\u0000\u00050\u0001\u0000\u0000\u0000\u0007B\u0001\u0000\u0000\u0000\t"+
		"G\u0001\u0000\u0000\u0000\u000bL\u0001\u0000\u0000\u0000\rP\u0001\u0000"+
		"\u0000\u0000\u000fZ\u0001\u0000\u0000\u0000\u0011`\u0001\u0000\u0000\u0000"+
		"\u0013b\u0001\u0000\u0000\u0000\u0015f\u0001\u0000\u0000\u0000\u0017h"+
		"\u0001\u0000\u0000\u0000\u0019s\u0001\u0000\u0000\u0000\u001b\u008e\u0001"+
		"\u0000\u0000\u0000\u001d\u0091\u0001\u0000\u0000\u0000\u001f \u0005<\u0000"+
		"\u0000 !\u0005!\u0000\u0000!\"\u0005-\u0000\u0000\"#\u0005-\u0000\u0000"+
		"#\'\u0001\u0000\u0000\u0000$&\t\u0000\u0000\u0000%$\u0001\u0000\u0000"+
		"\u0000&)\u0001\u0000\u0000\u0000\'(\u0001\u0000\u0000\u0000\'%\u0001\u0000"+
		"\u0000\u0000(*\u0001\u0000\u0000\u0000)\'\u0001\u0000\u0000\u0000*+\u0005"+
		"-\u0000\u0000+,\u0005-\u0000\u0000,-\u0005>\u0000\u0000-.\u0001\u0000"+
		"\u0000\u0000./\u0006\u0000\u0000\u0000/\u0004\u0001\u0000\u0000\u0000"+
		"01\u0005<\u0000\u000012\u0005!\u0000\u000023\u0001\u0000\u0000\u00003"+
		"4\u0007\u0000\u0000\u000045\u0007\u0001\u0000\u000056\u0007\u0002\u0000"+
		"\u000067\u0007\u0003\u0000\u000078\u0007\u0004\u0000\u000089\u0007\u0005"+
		"\u0000\u00009=\u0007\u0006\u0000\u0000:<\b\u0007\u0000\u0000;:\u0001\u0000"+
		"\u0000\u0000<?\u0001\u0000\u0000\u0000=;\u0001\u0000\u0000\u0000=>\u0001"+
		"\u0000\u0000\u0000>@\u0001\u0000\u0000\u0000?=\u0001\u0000\u0000\u0000"+
		"@A\u0005>\u0000\u0000A\u0006\u0001\u0000\u0000\u0000BC\u0005<\u0000\u0000"+
		"CD\u0005/\u0000\u0000DE\u0001\u0000\u0000\u0000EF\u0006\u0002\u0001\u0000"+
		"F\b\u0001\u0000\u0000\u0000GH\u0005<\u0000\u0000HI\u0001\u0000\u0000\u0000"+
		"IJ\u0006\u0003\u0001\u0000J\n\u0001\u0000\u0000\u0000KM\b\b\u0000\u0000"+
		"LK\u0001\u0000\u0000\u0000MN\u0001\u0000\u0000\u0000NL\u0001\u0000\u0000"+
		"\u0000NO\u0001\u0000\u0000\u0000O\f\u0001\u0000\u0000\u0000PT\u0007\t"+
		"\u0000\u0000QS\u0007\n\u0000\u0000RQ\u0001\u0000\u0000\u0000SV\u0001\u0000"+
		"\u0000\u0000TR\u0001\u0000\u0000\u0000TU\u0001\u0000\u0000\u0000UW\u0001"+
		"\u0000\u0000\u0000VT\u0001\u0000\u0000\u0000WX\u0006\u0005\u0002\u0000"+
		"X\u000e\u0001\u0000\u0000\u0000Y[\u0007\u000b\u0000\u0000ZY\u0001\u0000"+
		"\u0000\u0000[\\\u0001\u0000\u0000\u0000\\Z\u0001\u0000\u0000\u0000\\]"+
		"\u0001\u0000\u0000\u0000]^\u0001\u0000\u0000\u0000^_\u0006\u0006\u0000"+
		"\u0000_\u0010\u0001\u0000\u0000\u0000`a\u0005/\u0000\u0000a\u0012\u0001"+
		"\u0000\u0000\u0000bc\u0005>\u0000\u0000cd\u0001\u0000\u0000\u0000de\u0006"+
		"\b\u0003\u0000e\u0014\u0001\u0000\u0000\u0000fg\u0005=\u0000\u0000g\u0016"+
		"\u0001\u0000\u0000\u0000hi\u0005t\u0000\u0000ij\u0005h\u0000\u0000jk\u0005"+
		":\u0000\u0000kl\u0001\u0000\u0000\u0000lp\u0007\t\u0000\u0000mo\u0007"+
		"\f\u0000\u0000nm\u0001\u0000\u0000\u0000or\u0001\u0000\u0000\u0000pn\u0001"+
		"\u0000\u0000\u0000pq\u0001\u0000\u0000\u0000q\u0018\u0001\u0000\u0000"+
		"\u0000rp\u0001\u0000\u0000\u0000sw\u0007\r\u0000\u0000tv\u0007\u000e\u0000"+
		"\u0000ut\u0001\u0000\u0000\u0000vy\u0001\u0000\u0000\u0000wu\u0001\u0000"+
		"\u0000\u0000wx\u0001\u0000\u0000\u0000x\u001a\u0001\u0000\u0000\u0000"+
		"yw\u0001\u0000\u0000\u0000z\u0080\u0005\"\u0000\u0000{|\u0005\\\u0000"+
		"\u0000|\u007f\t\u0000\u0000\u0000}\u007f\b\u000f\u0000\u0000~{\u0001\u0000"+
		"\u0000\u0000~}\u0001\u0000\u0000\u0000\u007f\u0082\u0001\u0000\u0000\u0000"+
		"\u0080~\u0001\u0000\u0000\u0000\u0080\u0081\u0001\u0000\u0000\u0000\u0081"+
		"\u0083\u0001\u0000\u0000\u0000\u0082\u0080\u0001\u0000\u0000\u0000\u0083"+
		"\u008f\u0005\"\u0000\u0000\u0084\u008a\u0005\'\u0000\u0000\u0085\u0086"+
		"\u0005\\\u0000\u0000\u0086\u0089\t\u0000\u0000\u0000\u0087\u0089\b\u0010"+
		"\u0000\u0000\u0088\u0085\u0001\u0000\u0000\u0000\u0088\u0087\u0001\u0000"+
		"\u0000\u0000\u0089\u008c\u0001\u0000\u0000\u0000\u008a\u0088\u0001\u0000"+
		"\u0000\u0000\u008a\u008b\u0001\u0000\u0000\u0000\u008b\u008d\u0001\u0000"+
		"\u0000\u0000\u008c\u008a\u0001\u0000\u0000\u0000\u008d\u008f\u0005\'\u0000"+
		"\u0000\u008ez\u0001\u0000\u0000\u0000\u008e\u0084\u0001\u0000\u0000\u0000"+
		"\u008f\u001c\u0001\u0000\u0000\u0000\u0090\u0092\u0007\u000b\u0000\u0000"+
		"\u0091\u0090\u0001\u0000\u0000\u0000\u0092\u0093\u0001\u0000\u0000\u0000"+
		"\u0093\u0091\u0001\u0000\u0000\u0000\u0093\u0094\u0001\u0000\u0000\u0000"+
		"\u0094\u0095\u0001\u0000\u0000\u0000\u0095\u0096\u0006\r\u0000\u0000\u0096"+
		"\u001e\u0001\u0000\u0000\u0000\u0010\u0000\u0001\u0002\'=NT\\pw~\u0080"+
		"\u0088\u008a\u008e\u0093\u0004\u0006\u0000\u0000\u0005\u0001\u0000\u0002"+
		"\u0002\u0000\u0004\u0000\u0000";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}