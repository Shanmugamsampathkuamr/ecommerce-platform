import { useAuthStore } from '../stores/authStore';
import { User, Mail, Shield, Calendar } from 'lucide-react';

export default function Profile() {
  const { user } = useAuthStore();

  if (!user) return null;

  const details = [
    { icon: User, label: 'Name', value: user.name },
    { icon: Mail, label: 'Email', value: user.email },
    { icon: Shield, label: 'Role', value: user.role },
    { icon: Calendar, label: 'Member Since', value: 'N/A' },
  ];

  return (
    <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-8">
      <h1 className="text-2xl font-bold text-gray-900 mb-8">My Profile</h1>

      <div className="max-w-2xl">
        <div className="card overflow-hidden">
          <div className="bg-gradient-to-r from-primary-600 to-primary-800 p-6 sm:p-8">
            <div className="flex items-center gap-4">
              <div className="h-16 w-16 rounded-full bg-white/20 flex items-center justify-center">
                <User className="h-8 w-8 text-white" />
              </div>
              <div className="text-white">
                <h2 className="text-xl font-semibold">{user.name}</h2>
                <p className="text-primary-100">{user.email}</p>
              </div>
            </div>
          </div>
          <div className="p-6 sm:p-8 space-y-6">
            {details.map((detail) => (
              <div key={detail.label} className="flex items-center gap-4">
                <div className="h-10 w-10 rounded-lg bg-gray-100 flex items-center justify-center">
                  <detail.icon className="h-5 w-5 text-gray-600" />
                </div>
                <div>
                  <p className="text-sm text-gray-500">{detail.label}</p>
                  <p className="font-medium text-gray-900">{detail.value}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}