'use client';

import { useState, useEffect, useRef } from 'react';
import { useAuth } from '@/lib/auth-context';
import { useRouter } from 'next/navigation';
import { API_ENDPOINTS } from '@/lib/api-client';
import { Send, Bot, User, Loader2 } from 'lucide-react';
import TopBar from '@/components/TopBar';
import ReactMarkdown from 'react-markdown';

interface Message {
  messageId: string;
  role: 'user' | 'assistant';
  content: string;
  createdAt: string;
}

interface Session {
  sessionId: string;
  userId: string;
  createdAt: string;
  lastActive: string;
}

export default function ChatbotPage() {
  const router = useRouter();
  const { user, isLoading, isAuthenticated } = useAuth();
  const [sessionId, setSessionId] = useState<string | null>(null);
  const [messages, setMessages] = useState<Message[]>([]);
  const [inputMessage, setInputMessage] = useState('');
  const [isSending, setIsSending] = useState(false);
  const [isLoadingSession, setIsLoadingSession] = useState(true);
  const messagesEndRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      router.push('/auth/login');
    }
  }, [isLoading, isAuthenticated, router]);

  // Auto-scroll to bottom when messages change
  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  // Initialize session on mount
  useEffect(() => {
    if (isAuthenticated) {
      initializeSession();
    }
  }, [isAuthenticated]);

  const initializeSession = async () => {
    try {
      setIsLoadingSession(true);
      const response = await fetch(`${API_ENDPOINTS.chatbot}/sessions`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'X-User-Id': 'test-user',
        },
        body: JSON.stringify({
          context: {},
        }),
      });

      if (response.ok) {
        const session: Session = await response.json();
        setSessionId(session.sessionId);
        
        // Add welcome message
        setMessages([
          {
            messageId: 'welcome',
            role: 'assistant',
            content: "👋 Hi! I'm your fitness and nutrition assistant. I can help you with workout advice, nutrition guidance, and using the Pump Fiction app. What would you like to know?",
            createdAt: new Date().toISOString(),
          },
        ]);
      }
    } catch (error) {
      console.error('Failed to initialize session:', error);
    } finally {
      setIsLoadingSession(false);
    }
  };

  const sendMessage = async () => {
    if (!inputMessage.trim() || !sessionId || isSending) return;

    const userMessage = inputMessage.trim();
    setInputMessage('');
    setIsSending(true);

    // Add user message optimistically
    const tempUserMessage: Message = {
      messageId: `temp-${Date.now()}`,
      role: 'user',
      content: userMessage,
      createdAt: new Date().toISOString(),
    };
    setMessages(prev => [...prev, tempUserMessage]);

    try {
      const response = await fetch(`${API_ENDPOINTS.chatbot}/sessions/${sessionId}/messages`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'X-User-Id': 'test-user',
        },
        body: JSON.stringify({
          role: 'user',
          content: userMessage,
        }),
      });

      if (response.ok) {
        const assistantMessage: Message = await response.json();
        setMessages(prev => [...prev, assistantMessage]);
      } else {
        // Show error message
        setMessages(prev => [
          ...prev,
          {
            messageId: `error-${Date.now()}`,
            role: 'assistant',
            content: "I'm having trouble connecting right now. Please try again in a moment.",
            createdAt: new Date().toISOString(),
          },
        ]);
      }
    } catch (error) {
      console.error('Failed to send message:', error);
      setMessages(prev => [
        ...prev,
        {
          messageId: `error-${Date.now()}`,
          role: 'assistant',
          content: "I'm having trouble connecting right now. Please try again in a moment.",
          createdAt: new Date().toISOString(),
        },
      ]);
    } finally {
      setIsSending(false);
    }
  };

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      sendMessage();
    }
  };

  if (isLoading || isLoadingSession) {
    return (
      <div className="min-h-screen bg-background flex items-center justify-center">
        <div className="text-center">
          <Loader2 className="w-12 h-12 animate-spin text-primary mx-auto mb-4" />
          <p className="text-muted-foreground">Initializing AI assistant...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background">
      <TopBar
        title="AI Assistant"
        subtitle="Fitness & Nutrition Guidance"
        showBack={true}
        onBackClick={() => router.push('/')}
      />

      {/* Chat Area */}
      <div className="container mx-auto px-4 py-6 max-w-4xl">
        <div className="bg-gradient-to-br from-gray-800 to-gray-900 rounded-lg shadow-lg overflow-hidden" style={{ height: 'calc(100vh - 240px)' }}>
          {/* Messages */}
          <div className="h-full overflow-y-auto p-6 space-y-6">
            {messages.map((message) => (
              <div
                key={message.messageId}
                className={`flex items-start space-x-3 ${
                  message.role === 'user' ? 'flex-row-reverse space-x-reverse' : ''
                }`}
              >
                {/* Avatar */}
                <div
                  className={`flex-shrink-0 w-10 h-10 rounded-full flex items-center justify-center ${
                    message.role === 'user'
                      ? 'bg-gradient-to-br from-purple-600 to-blue-600'
                      : 'bg-gradient-to-br from-purple-500 to-blue-500'
                  }`}
                >
                  {message.role === 'user' ? (
                    <User className="w-5 h-5 text-white" />
                  ) : (
                    <Bot className="w-5 h-5 text-white" />
                  )}
                </div>

                {/* Message Content */}
                <div
                  className={`flex-1 px-4 py-3 rounded-lg ${
                    message.role === 'user'
                      ? 'bg-gradient-to-r from-purple-600 to-blue-600'
                      : 'bg-gray-100 text-gray-900'
                  }`}
                >
                  <div className={`text-sm leading-relaxed ${
                    message.role === 'user' ? 'text-white' : ''
                  }`}>
                    <ReactMarkdown
                      components={{
                        // Style headers
                        h1: ({ node, ...props }) => <h1 className="text-lg font-bold mb-2" {...props} />,
                        h2: ({ node, ...props }) => <h2 className="text-base font-bold mb-2" {...props} />,
                        h3: ({ node, ...props }) => <h3 className="text-sm font-bold mb-1" {...props} />,
                        // Style lists
                        ul: ({ node, ...props }) => <ul className="list-disc list-inside mb-2 space-y-1" {...props} />,
                        ol: ({ node, ...props }) => <ol className="list-decimal list-inside mb-2 space-y-1" {...props} />,
                        li: ({ node, ...props }) => <li className="ml-2" {...props} />,
                        // Style paragraphs
                        p: ({ node, ...props }) => <p className="mb-2 last:mb-0" {...props} />,
                        // Style bold
                        strong: ({ node, ...props }) => <strong className="font-bold" {...props} />,
                        // Style code
                        code: ({ node, ...props }) => (
                          <code className={`px-1 py-0.5 rounded text-xs ${
                            message.role === 'user' 
                              ? 'bg-white/20' 
                              : 'bg-gray-200'
                          }`} {...props} />
                        ),
                      }}
                    >
                      {message.content}
                    </ReactMarkdown>
                  </div>
                </div>
              </div>
            ))}

            {/* Loading indicator */}
            {isSending && (
              <div className="flex items-start space-x-3">
                <div className="flex-shrink-0 w-10 h-10 rounded-full bg-gradient-to-br from-purple-500 to-blue-500 flex items-center justify-center">
                  <Bot className="w-5 h-5 text-white" />
                </div>
                <div className="flex-1 px-4 py-3 rounded-lg bg-gray-100">
                  <div className="flex items-center space-x-2">
                    <Loader2 className="w-4 h-4 animate-spin text-gray-500" />
                    <span className="text-sm text-gray-500">Thinking...</span>
                  </div>
                </div>
              </div>
            )}

            <div ref={messagesEndRef} />
          </div>
        </div>

        {/* Input Area */}
        <div className="mt-4 bg-gradient-to-br from-purple-50 to-blue-50 rounded-lg shadow-lg p-4">
          <div className="flex items-center space-x-4">
            <input
              type="text"
              value={inputMessage}
              onChange={(e) => setInputMessage(e.target.value)}
              onKeyPress={handleKeyPress}
              placeholder="Ask me anything about fitness, nutrition, or the app..."
              className="flex-1 px-4 py-3 bg-white text-gray-900 border border-purple-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-purple-500 focus:border-transparent placeholder:text-gray-500"
              disabled={isSending}
            />
            <button
              onClick={sendMessage}
              disabled={!inputMessage.trim() || isSending}
              className="px-6 py-3 bg-gradient-to-r from-purple-600 to-blue-600 text-white rounded-lg font-medium hover:from-purple-700 hover:to-blue-700 transition-all disabled:opacity-50 disabled:cursor-not-allowed flex items-center space-x-2"
            >
              <Send className="w-5 h-5" />
              <span>Send</span>
            </button>
          </div>

          {/* Suggested Prompts */}
          <div className="mt-4 flex flex-wrap gap-2">
            <button
              onClick={() => setInputMessage('What are some good chest exercises?')}
              className="px-3 py-1 text-sm bg-purple-50 text-purple-700 hover:bg-purple-100 rounded-full transition-colors border border-purple-200"
              disabled={isSending}
            >
              💪 Chest exercises
            </button>
            <button
              onClick={() => setInputMessage('How much protein should I eat?')}
              className="px-3 py-1 text-sm bg-purple-50 text-purple-700 hover:bg-purple-100 rounded-full transition-colors border border-purple-200"
              disabled={isSending}
            >
              🥗 Protein intake
            </button>
            <button
              onClick={() => setInputMessage('Tips for losing weight?')}
              className="px-3 py-1 text-sm bg-purple-50 text-purple-700 hover:bg-purple-100 rounded-full transition-colors border border-purple-200"
              disabled={isSending}
            >
              ⚖️ Weight loss
            </button>
            <button
              onClick={() => setInputMessage('Show me leg workout ideas')}
              className="px-3 py-1 text-sm bg-purple-50 text-purple-700 hover:bg-purple-100 rounded-full transition-colors border border-purple-200"
              disabled={isSending}
            >
              🦵 Leg workouts
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
