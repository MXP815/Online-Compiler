import { useEffect, useRef } from 'react';

interface TerminalProps {
  output: string;
}

function Terminal({ output }: TerminalProps) {
  const terminalRef = useRef<HTMLPreElement>(null);

  useEffect(() => {
    if (terminalRef.current) {
      terminalRef.current.scrollTop = terminalRef.current.scrollHeight;
    }
  }, [output]);

  return (
    <div className="h-full flex flex-col bg-gray-900">
      <div className="flex items-center gap-2 px-3 py-2 bg-gray-800 border-b border-gray-700">
        <div className="flex gap-1.5">
          <span className="w-3 h-3 rounded-full bg-red-500"></span>
          <span className="w-3 h-3 rounded-full bg-yellow-500"></span>
          <span className="w-3 h-3 rounded-full bg-green-500"></span>
        </div>
        <span className="text-gray-400 text-sm ml-2">终端输出</span>
      </div>
      <div className="flex-1 overflow-auto p-3">
        <pre
          ref={terminalRef}
          className="text-sm font-mono text-green-400 whitespace-pre-wrap break-all"
        >
          {output || (
            <span className="text-gray-500">
              <span className="inline mr-1">{'>'}</span>
              等待编译...
            </span>
          )}
        </pre>
      </div>
    </div>
  );
}

export default Terminal;