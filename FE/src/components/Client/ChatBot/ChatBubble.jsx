export default function ChatBubble({ role, content }) {
  return (
    <div className={`chat-bubble ${role}`}>
      {content}
    </div>
  );
}
