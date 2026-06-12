import { useSelector } from 'react-redux';
import { UserOutlined } from '@ant-design/icons';
import type { RootState } from '@/store';
import type { Collaborator } from '@/types/model';

function UserList() {
  const { collaborators } = useSelector((state: RootState) => state.collaboration);

  return (
    <div className="h-full flex flex-col">
      <div className="p-3 border-b">
        <span className="font-medium">在线协作</span>
      </div>
      <div className="flex-1 overflow-y-auto p-2">
        {collaborators.length === 0 ? (
          <p className="text-gray-400 text-sm text-center py-4">暂无其他协作者</p>
        ) : (
          collaborators.map((collaborator: Collaborator) => (
            <div
              key={collaborator.userId}
              className={`flex items-center gap-2 px-2 py-2 rounded transition-colors ${
                collaborator.isOnline ? 'hover:bg-gray-100' : 'opacity-50'
              }`}
            >
              <div className="relative">
                <UserOutlined className="text-gray-400" size={20} />
                <span
                  className={`absolute -bottom-0.5 -right-0.5 w-2.5 h-2.5 rounded-full border border-white ${
                    collaborator.isOnline ? 'bg-green-500' : 'bg-gray-300'
                  }`}
                ></span>
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-sm truncate">{collaborator.username}</p>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}

export default UserList;